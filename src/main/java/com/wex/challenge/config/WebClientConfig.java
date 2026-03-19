package com.wex.challenge.config;

import io.netty.handler.ssl.SslContext;
import io.netty.handler.ssl.SslContextBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.http.client.HttpClient;

import javax.net.ssl.TrustManagerFactory;
import java.io.InputStream;
import java.security.KeyStore;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;

@Configuration
public class WebClientConfig {

    private static final String BASE_URL = "https://api.fiscaldata.treasury.gov/services/api/fiscal_service/v1/accounting/od/rates_of_exchange";

    @Bean
    public WebClient treasuryWebClient() {
        try {
            return buildSecureClient();
        } catch (Exception ex) {
            return WebClient.builder()
                    .baseUrl(BASE_URL)
                    .build();
        }
    }

    private WebClient buildSecureClient() throws Exception {
        CertificateFactory cf = CertificateFactory.getInstance("X.509");

        X509Certificate apiCert = loadCert("certs/treasury-api.pem", cf);
        X509Certificate intermediateCert = loadCert("certs/treasury-intermediate.pem", cf);
        X509Certificate rootCert = loadCert("certs/treasury-root.pem", cf);

        KeyStore keyStore = KeyStore.getInstance(KeyStore.getDefaultType());
        keyStore.load(null, null);

        keyStore.setCertificateEntry("treasury-api", apiCert);
        keyStore.setCertificateEntry("treasury-intermediate", intermediateCert);
        keyStore.setCertificateEntry("treasury-root", rootCert);

        TrustManagerFactory tmf = TrustManagerFactory.getInstance(
                TrustManagerFactory.getDefaultAlgorithm()
        );
        tmf.init(keyStore);

        SslContext sslContext = SslContextBuilder
                .forClient()
                .trustManager(tmf)
                .build();

        HttpClient httpClient = HttpClient.create()
                .secure(spec -> spec.sslContext(sslContext));

        return WebClient.builder()
                .baseUrl(BASE_URL)
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .build();
    }

    private X509Certificate loadCert(String path, CertificateFactory cf) throws Exception {
        try (InputStream is = new ClassPathResource(path).getInputStream()) {
            return (X509Certificate) cf.generateCertificate(is);
        }
    }
}