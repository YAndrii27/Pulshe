package com.yandrii27.pulshe.dto;

import java.util.List;

public record DNSLookupResponse(
        String domain,
        String resolver,
        List<DNSRecordResponse> records,
        String status
) {}