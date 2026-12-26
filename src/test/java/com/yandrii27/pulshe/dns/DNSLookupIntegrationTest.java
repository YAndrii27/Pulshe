package com.yandrii27.pulshe.dns;

import com.yandrii27.pulshe.dto.DNSLookupResponse;
import org.junit.jupiter.api.Test;
import org.xbill.DNS.Type;

import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class DNSLookupIntegrationTest {

    @Test
    void shouldResolveARecord() throws Exception {
        DNSLookupResponse response = DNSRecordMapper
                .lookupReadable("example.com", Type.A)
                .get(5, TimeUnit.SECONDS);

        assertNotNull(response);
        assertEquals("NOERROR", response.status());
        assertFalse(response.records().isEmpty());
        assertTrue(response.records().stream()
                .anyMatch(record -> record.type().equals("A")));
    }
}