package com.yandrii27.pulshe.http;

import java.net.http.HttpResponse;
import java.util.List;

public record RedirectResult(
        HttpResponse<Void> finalResponse,
        List<String> redirectChain,
        long responseTimeMs
) {}
