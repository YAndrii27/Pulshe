package com.yandrii27.pulshe.dto;

import com.yandrii27.pulshe.domain.model.CheckStatus;

public record UptimeCheckResponse(
        int httpStatusCode,
        CheckStatus status
) {}
