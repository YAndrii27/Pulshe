package com.yandrii27.pulshe.http;

import com.yandrii27.pulshe.dto.HTTPCheckResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class HTTPLookupServiceTest {

    private HTTPLookupService service;

    @BeforeEach
    void setUp() {
        service = new HTTPLookupService();
    }

    @Test
    void shouldCheckSuccessfulWebsite() throws Exception {
        HTTPCheckResponse response = service
                .getHTTPCheckResponse("https://example.com")
                .get(15, TimeUnit.SECONDS);

        assertEquals(200, response.statusCode());
        assertEquals("https://example.com", response.finalUrl());
        assertFalse(response.redirectChain().isEmpty());
        assertTrue(response.responseTimeMs() >= 0);
        assertTrue(response.successful());
    }

    @Test
    void shouldFollowRedirects() throws Exception {
        HTTPCheckResponse response = service
                .getHTTPCheckResponse("http://google.com")
                .get(20, TimeUnit.SECONDS);

        assertTrue(response.redirectChain().size() > 1);
        assertTrue(response.finalUrl().startsWith("http://www"));
        assertTrue(response.successful());
    }

    @Test
    void shouldReturnResponseHeaders() throws Exception {
        HTTPCheckResponse response = service
                .getHTTPCheckResponse("https://example.com")
                .get(15, TimeUnit.SECONDS);

        assertNotNull(response.headers());
        assertFalse(response.headers().isEmpty());
        assertNotNull(response.contentType());
        assertNotNull(response.httpVersion());
    }

    @Test
    void shouldFailForInvalidUrl() {
        assertThrows(
                Exception.class,
                () -> service
                        .getHTTPCheckResponse("not-a-valid-url")
                        .get(5, TimeUnit.SECONDS)
        );
    }
}