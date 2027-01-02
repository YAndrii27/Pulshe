package com.yandrii27.pulshe.uptime;

import com.yandrii27.pulshe.domain.model.CheckStatus;
import com.yandrii27.pulshe.dto.UptimeCheckResponse;
import com.yandrii27.pulshe.http.RedirectResolver;

import java.net.http.HttpClient;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;

public class UptimeCheckerService {
    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .followRedirects(HttpClient.Redirect.NEVER)
            .build();

    public UptimeCheckerService() {
    }

    public CompletableFuture<UptimeCheckResponse> check(String domainName) {
        return new RedirectResolver(client).getRedirectChain(domainName)
                .thenApply(redirectResult -> {
                    HttpResponse<Void> finalResponse = redirectResult.finalResponse();
                    CheckStatus status;

                    if (finalResponse.statusCode() >= 200 && finalResponse.statusCode() < 400) {
                        status = CheckStatus.UP;
                    } else {
                        status = CheckStatus.DOWN;
                    }

                    return new UptimeCheckResponse(
                            finalResponse.statusCode(),
                            status
                    );
                });
    }
}
