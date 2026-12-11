package com.axhub.backend.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "axhub")
public record AxhubProperties(String baseUrl, String apiKey, String model, int maxTokens) {}
