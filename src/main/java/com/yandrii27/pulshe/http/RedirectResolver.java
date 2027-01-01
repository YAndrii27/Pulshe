package com.yandrii27.pulshe.http;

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

public class RedirectResolver {
    private final HttpClient client;

    private static final int MAX_REDIRECTS = 10;

    public RedirectResolver() {
         client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .followRedirects(HttpClient.Redirect.NEVER)
                .build();
    }

    public RedirectResolver(HttpClient client) {
        this.client = client;
    }

    public CompletableFuture<RedirectResult> getRedirectChain(String domainName) {
        return CompletableFuture.supplyAsync(() -> {
            List<String> redirectChain = new ArrayList<>();

            Set<String> visited = new HashSet<>();

            URI currentUri = URI.create(domainName);

            long start = System.nanoTime();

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
                        long elapsedMs = TimeUnit.NANOSECONDS.toMillis(
                                System.nanoTime() - start
                        );
                        return new RedirectResult(
                                response,
                                redirectChain,
                                elapsedMs
                        );
                    }

                    String location = response.headers()
                            .firstValue("Location")
                            .orElse(null);

                    if (location == null) {
                        long elapsedMs = TimeUnit.NANOSECONDS.toMillis(
                                System.nanoTime() - start
                        );
                        
                        return new RedirectResult(
                                response,
                                redirectChain,
                                elapsedMs
                        );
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
