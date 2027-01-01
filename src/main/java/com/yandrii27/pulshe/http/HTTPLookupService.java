package com.yandrii27.pulshe.http;

import com.yandrii27.pulshe.dto.HTTPCheckResponse;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.TimeUnit;

public class HTTPLookupService {
    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .followRedirects(HttpClient.Redirect.NEVER)
            .build();

    private static final int MAX_REDIRECTS = 10;

    public CompletableFuture<HTTPCheckResponse> getHTTPCheckResponse(
            String domainName
    ) {
        return getRedirectChain(domainName)
                .thenCompose(redirectChain -> {

                    if (redirectChain.isEmpty()) {
                        return CompletableFuture.failedFuture(
                                new IllegalStateException("Empty redirect chain")
                        );
                    }

                    String lastURI = redirectChain.getLast();

                    return getHTTPResponse(lastURI)
                            .thenApply(result -> {
                                HttpResponse<Void> response = result.response();
                                return new HTTPCheckResponse(
                                        domainName,
                                        response.statusCode(),
                                        lastURI,
                                        redirectChain,
                                        result.responseTimeMs(),
                                        response.headers().map(),
                                        response.headers().firstValue("Content-Type").orElse("N/a"),
                                        response.headers().firstValueAsLong("Content-Length").orElse(0),
                                        response.version().toString(),
                                        response.statusCode() >= 200 && response.statusCode() < 400
                                );
                            });
                });
    }

    public CompletableFuture<HTTPResponseResult> getHTTPResponse(String url) {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(10))
                .GET()
                .build();

        long start = System.nanoTime();

        return client.sendAsync(request, HttpResponse.BodyHandlers.discarding())
                .thenApply(response -> {
                    long elapsedMs = TimeUnit.NANOSECONDS.toMillis(
                            System.nanoTime() - start
                    );

                    return new HTTPResponseResult(response, elapsedMs);
                });
    }

    public CompletableFuture<List<String>> getRedirectChain(String domainName) {
        return CompletableFuture.supplyAsync(() -> {
            List<String> redirectChain = new ArrayList<>();
            Set<String> visited = new HashSet<>();

            URI currentUri = URI.create(domainName);

            for (int i = 0; i <= MAX_REDIRECTS; i++) {
                String currentUrl = currentUri.toString();

                if (!visited.add(currentUrl)) {
                    throw new IllegalStateException("Redirect loop detected");
                }

                redirectChain.add(currentUrl);

                HttpRequest request = HttpRequest.newBuilder()
                        .uri(currentUri)
                        .timeout(Duration.ofSeconds(10))
                        .GET()
                        .build();

                try {
                    HttpResponse<Void> response = client.send(
                            request,
                            HttpResponse.BodyHandlers.discarding()
                    );

                    int status = response.statusCode();

                    if (status != 301 && status != 302 &&
                            status != 303 && status != 307 &&
                            status != 308) {
                        return redirectChain;
                    }

                    String location = response.headers()
                            .firstValue("Location")
                            .orElse(null);

                    if (location == null) {
                        return redirectChain;
                    }

                    currentUri = currentUri.resolve(location);

                } catch (IOException e) {
                    throw new CompletionException(e);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new CompletionException(e);
                }
            }

            throw new IllegalStateException("Too many redirects");
        });
    }


}
