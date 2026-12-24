package io.centralweb.labs_service.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

    @Value("${app.piston.base-url}")
    private String pistonBaseUrl;

    @Bean("pistonRestClient")
    public RestClient pistonRestClient(RestClient.Builder builder) {
        return builder.baseUrl(pistonBaseUrl)
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }
}
