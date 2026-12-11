package com.axhub.backend.product;

import java.math.BigDecimal;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record Product(
        String id,
        String title,
        BigDecimal price,
        Double rating,
        Integer ratingCount,
        String category,
        String store,
        String description,
        List<String> features,
        String imageUrl) {

    public String embeddingText() {
        String featureText = features == null ? "" : String.join(". ", features);
        return String.join("\n", title, description == null ? "" : description, featureText);
    }
}
