package com.yandrii27.pulshe.tls;

import com.yandrii27.pulshe.dto.TLSCheckResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class TLSLookupServiceTest {

    private TLSLookupService service;

    @BeforeEach
    void setUp() {
        service = new TLSLookupService();
    }

    @Test
    void shouldCompleteTLSHandshake() throws Exception {
        TLSCheckResponse response = service.checkTLS("https://example.com");

        assertNotNull(response);
        assertTrue(response.successful());
        assertNotNull(response.protocol());
        assertNotNull(response.cipherSuite());
        assertTrue(response.handshakeTimeMs() >= 0);
    }

    @Test
    void shouldRetrieveCertificateInformation() throws Exception {
        TLSCheckResponse response = service.checkTLS("https://example.com");

        assertNotNull(response.subject());
        assertNotNull(response.issuer());
        assertNotNull(response.serialNumber());
        assertNotNull(response.validFrom());
        assertNotNull(response.validUntil());
    }

    @Test
    void shouldReturnValidCertificateDates() throws Exception {
        TLSCheckResponse response = service.checkTLS("https://example.com");

        assertTrue(response.validFrom().isBefore(response.validUntil()));
        assertTrue(response.validUntil().isAfter(Instant.now()));
    }

    @Test
    void shouldSupportDomainWithoutProtocol() throws Exception {
        TLSCheckResponse response = service.checkTLS("example.com");

        assertTrue(response.successful());
    }

    @Test
    void shouldFailForInvalidDomain() {
        assertThrows(
                Exception.class,
                () -> service.checkTLS("https://this-domain-should-not-exist.invalid")
        );
    }

    @Test
    void shouldFailForUntrustedCertificate() {
        assertThrows(
                Exception.class,
                () -> service.checkTLS("https://expired.badssl.com")
        );
    }
}