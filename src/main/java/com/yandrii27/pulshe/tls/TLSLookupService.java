package com.yandrii27.pulshe.tls;

import com.yandrii27.pulshe.dto.TLSCheckResponse;

import javax.net.ssl.SSLParameters;
import javax.net.ssl.SSLSession;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.URI;
import java.security.cert.X509Certificate;
import java.util.concurrent.TimeUnit;

public class TLSLookupService {
    public TLSCheckResponse checkTLS(String domainName) throws IOException {
        URI uri = URI.create(domainName);

        String host = uri.getHost();
        int port = uri.getPort() == -1 ? 443 : uri.getPort();

        SSLSocketFactory factory =
                (SSLSocketFactory) SSLSocketFactory.getDefault();

        try (Socket tcpSocket = new Socket()) {
            tcpSocket.connect(new InetSocketAddress(host, port), 5000);
            tcpSocket.setSoTimeout(5000);

            try (SSLSocket sslSocket = (SSLSocket) factory.createSocket(
                    tcpSocket, host, port, true
            )) {
                SSLParameters params = sslSocket.getSSLParameters();

                params.setEndpointIdentificationAlgorithm("HTTPS");

                sslSocket.setSSLParameters(params);

                long start = System.nanoTime();
                sslSocket.startHandshake();

                long handshakeTimeMs = TimeUnit.NANOSECONDS.toMillis(
                        System.nanoTime() - start
                );

                SSLSession session = sslSocket.getSession();

                X509Certificate certificate =
                        (X509Certificate) session.getPeerCertificates()[0];

                return new TLSCheckResponse(
                        host,
                        session.getProtocol(),
                        session.getCipherSuite(),
                        handshakeTimeMs,
                        certificate.getSubjectX500Principal().getName(),
                        certificate.getIssuerX500Principal().getName(),
                        certificate.getNotBefore().toInstant(),
                        certificate.getNotAfter().toInstant(),
                        certificate.getSerialNumber().toString(),
                        true
                );
            }
        }
    }
}
