package com.yandrii27.pulshe.dto;

import java.util.List;
import java.util.Map;

public record HTTPCheckResponse(
        String url,
        int statusCode,
        String finalUrl,
        List<String> redirectChain,
        long responseTimeMs,
        Map<String, List<String>> headers,
        String contentType,
        long contentLength,
        String httpVersion,
        boolean successful
) {}
