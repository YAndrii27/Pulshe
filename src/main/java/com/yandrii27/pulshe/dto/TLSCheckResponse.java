package com.yandrii27.pulshe.dto;

import java.time.Instant;

public record TLSCheckResponse(
        String domain,
        String protocol,
        String cipherSuite,
        long handshakeTimeMs,
        String subject,
        String issuer,
        Instant validFrom,
        Instant validUntil,
        String serialNumber,
        boolean successful
) {}