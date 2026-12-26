package com.yandrii27.pulshe.dto;

public record DNSRecordResponse(
        String name,
        String type,
        long ttl,
        String value
) {}
