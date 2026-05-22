package com.enterprise.order_service.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;

/**
 * AppConfig — Application beans configuration
 *
 * WHY RestTemplateBuilder instead of new RestTemplate()?
 *
 * 1. Timeout configuration:
 *    Default RestTemplate waits FOREVER. In microservices,
 *    waiting 30 seconds for another service means holding threads
 *    — threads are precious resources. Set timeouts.
 *
 * 2. Connection pooling:
 *    Without pooling, every HTTP request opens a new TCP connection.
 *    Connection reuse is critical for performance.
 *
 * 3. Error handling:
 *    We'll add custom error handling later.
 */
@Configuration
public class AppConfig {

    @Value("${resttemplate.connect-timeout:5000}")
    private int connectTimeout;

    @Value("${resttemplate.read-timeout:5000}")
    private int readTimeout;

    /**
     * The RestTemplate bean fully configured for production use.
     *
     * RestTemplateBuilder (Spring Boot auto-configured):
     * - Uses UTF-8 encoding by default
     * - Registers Jackson message converters
     * - Supports builder pattern for easy customization
     *
     * Why these specific timeouts?
     * - connectTimeout: How long to wait for TCP connection establishment
     * - readTimeout: How long to wait for the first byte of response data
     *   (After connection is established, waiting for the response)
     *
     * Why 5 seconds each?
     * In microservices, downstream services SHOULD respond in
     * milliseconds. If they take 5+ seconds, something is wrong.
     * Better to fail fast than to hang threads.
     */
    @Bean
    public RestTemplate restTemplate(RestTemplateBuilder builder) {
        return builder
                .connectTimeout(Duration.ofMillis(connectTimeout))
                .readTimeout(Duration.ofMillis(readTimeout))
                .build();
    }
}
