package com.apimonitor.config;

import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;

@Configuration
public class RestTemplateConfig {

    @Bean
    public RestTemplate restTemplate(RestTemplateBuilder builder) {
        return builder
                // If connection takes more than 10 seconds — give up
                .connectTimeout(Duration.ofSeconds(10))
                // If endpoint doesn't respond within 10 seconds — give up
                .readTimeout(Duration.ofSeconds(10))
                .build();
    }
}