package com.axhub.backend.llm;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

public class AnthropicModels {

    public record Message(String role, String content) {}

    public record MessagesRequest(
            String model, @JsonProperty("max_tokens") int maxTokens, List<Message> messages) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ContentBlock(String type, String text) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record MessagesResponse(List<ContentBlock> content) {}
}
