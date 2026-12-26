package com.yandrii27.pulshe.dns;

import com.yandrii27.pulshe.dto.DNSRecordResponse;
import org.junit.jupiter.api.Test;
import org.xbill.DNS.*;
import org.xbill.DNS.Record;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DNSRecordMapperTest {

    @Test
    void shouldMapARecord() throws Exception {
        Record record = Record.newRecord(
                Name.fromString("example.com."),
                Type.A,
                DClass.IN
        );

        DNSRecordResponse result =
                DNSRecordMapper.mapRecordResponse(record);

        assertEquals("example.com.", result.name());
        assertEquals("A", result.type());
        assertEquals(0, result.ttl());
    }
}