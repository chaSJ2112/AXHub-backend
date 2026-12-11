package com.axhub.backend.embedding;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

public class VoyageModels {

    public record EmbeddingRequest(
            List<String> input, String model, @JsonProperty("output_dimension") int outputDimension) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record EmbeddingData(float[] embedding, int index) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record EmbeddingResponse(List<EmbeddingData> data) {}
}
