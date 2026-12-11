package com.axhub.backend.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "voyage")
public record VoyageProperties(String baseUrl, String apiKey, String model, int outputDimension) {}
