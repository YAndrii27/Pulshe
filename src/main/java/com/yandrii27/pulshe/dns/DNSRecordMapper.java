package com.yandrii27.pulshe.dns;

import com.yandrii27.pulshe.dto.DNSLookupResponse;
import com.yandrii27.pulshe.dto.DNSRecordResponse;
import org.xbill.DNS.*;
import org.xbill.DNS.Record;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class DNSRecordMapper {
    public static DNSRecordResponse mapRecordResponse(Record record) {
        return new DNSRecordResponse(
                record.getName().toString(),
                Type.string(record.getType()),
                record.getTTL(),
                record.rdataToString()
        );
    }

    public static CompletableFuture<DNSLookupResponse> lookupReadable(
            String domain,
            int recordType,
            String resolver
    ) throws IOException {
        DNSLookupService dnsLookup = new DNSLookupService(resolver);
        return dnsLookup.lookup(domain, recordType).thenApply( response -> {
            List<DNSRecordResponse> records = response
                    .getSection(Section.ANSWER)
                    .stream()
                    .map(DNSRecordMapper::mapRecordResponse)
                    .toList();

            return new DNSLookupResponse(
                    domain,
                    resolver,
                    records,
                    Rcode.string(response.getRcode())
            );
        });
    }

    public static CompletableFuture<DNSLookupResponse> lookupReadable(
            String domain,
            int recordType
    ) throws IOException {
        return lookupReadable(domain, recordType, "8.8.8.8");
    }
}
