package com.yandrii27.pulshe.dns;

import org.junit.jupiter.api.Test;
import org.xbill.DNS.Message;
import org.xbill.DNS.Rcode;
import org.xbill.DNS.Section;
import org.xbill.DNS.Type;
import org.xbill.DNS.Record;

import java.net.UnknownHostException;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class DNSLookupServiceTest {

    private final DNSLookupService dnsLookupService =
            new DNSLookupService();

    DNSLookupServiceTest() throws UnknownHostException {}

    @Test
    void shouldLookupARecord() throws Exception {
        Message response = dnsLookupService
                .lookup("example.com.", Type.A)
                .get(5, TimeUnit.SECONDS);

        assertNotNull(response);
        assertEquals(Rcode.NOERROR, response.getRcode());

        List<Record> records =
                response.getSection(Section.ANSWER);

        assertFalse(records.isEmpty());
        assertTrue(records.stream()
                .anyMatch(record -> record.getType() == Type.A));
    }
}