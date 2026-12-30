package com.alps.config;

import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestTemplate;

@Configuration
public class RestClientConfig {

    @Bean(name = "aiRestTemplate")
    public RestTemplate aiRestTemplate(
            RestTemplateBuilder builder,
            @Value("${alps.ai.connect-timeout-ms:3000}") long connectTimeoutMs,
            @Value("${alps.ai.read-timeout-ms:5000}") long readTimeoutMs
    ) {
        return builder
                .setConnectTimeout(Duration.ofMillis(connectTimeoutMs))
                .setReadTimeout(Duration.ofMillis(readTimeoutMs))
                .build();
    }

    @Bean(name = "aiRestClient")
    public RestClient aiRestClient(
            RestTemplate aiRestTemplate,
            @Value("${alps.ai.base-url:http://localhost:8000}") String baseUrl
    ) {
        return RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory((uri, httpMethod) -> aiRestTemplate.getRequestFactory().createRequest(uri, httpMethod))
                .build();
    }
}
