package com.motorcalculo.AplicacionPayroll.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.Set;

/**
 * Configuración del cliente HTTP empresarial (RestClient).
 * Establece timeouts estrictos y filtros de logging seguros (enmascaramiento de credenciales).
 */
@Slf4j
@Configuration
public class HttpClientConfig {

    private static final Set<String> SENSITIVE_HEADERS = Set.of(
            HttpHeaders.AUTHORIZATION.toLowerCase(),
            "x-api-key",
            "apikey",
            "secret",
            "cookie",
            "token"
    );

    @Bean
    public RestClient.Builder restClientBuilder() {
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();

        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(Duration.ofSeconds(20));

        return RestClient.builder()
                .requestFactory(requestFactory)
                .requestInterceptor(secureLoggingInterceptor());
    }

    @Bean
    public RestClient restClient(RestClient.Builder restClientBuilder) {
        return restClientBuilder.build();
    }

    private ClientHttpRequestInterceptor secureLoggingInterceptor() {
        return (request, body, execution) -> {
            log.debug("HTTP Request: [{}] {}", request.getMethod(), request.getURI());
            if (log.isTraceEnabled()) {
                request.getHeaders().forEach((headerName, values) -> {
                    if (SENSITIVE_HEADERS.contains(headerName.toLowerCase())) {
                        log.trace("Header {}: [REDACTED]", headerName);
                    } else {
                        log.trace("Header {}: {}", headerName, values);
                    }
                });
            }
            return execution.execute(request, body);
        };
    }
}
