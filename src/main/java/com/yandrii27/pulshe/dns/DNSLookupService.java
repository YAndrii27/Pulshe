package com.yandrii27.pulshe.dns;

import org.xbill.DNS.*;
import org.xbill.DNS.Record;

import java.io.IOException;
import java.net.UnknownHostException;
import java.util.concurrent.CompletableFuture;

public class DNSLookupService {

    private final Resolver resolver;

    public DNSLookupService(String hostName) throws UnknownHostException {
        this.resolver = new SimpleResolver(hostName);
    }

    public DNSLookupService() throws UnknownHostException {
        this.resolver = new SimpleResolver("8.8.8.8");
    }

    private Name appendDotIfNeeded(String domainName) throws TextParseException {
        return Name.fromString(
                domainName.endsWith(".") ? domainName : domainName + "."
        );
    }

    public CompletableFuture<Message> lookup(String domain, int recordType) throws IOException {

        Name name = appendDotIfNeeded(domain);

        Record question = Record.newRecord(
                name,
                recordType,
                DClass.IN
        );

        Message query = Message.newQuery(question);

        return resolver.sendAsync(query).toCompletableFuture();
    }
}
