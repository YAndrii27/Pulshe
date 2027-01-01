package com.yandrii27.pulshe.http;

import java.net.http.HttpResponse;

public record HTTPResponseResult(
        HttpResponse<Void> response,
        long responseTimeMs
) {}
