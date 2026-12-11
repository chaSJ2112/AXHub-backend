package com.axhub.backend.llm;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.axhub.backend.config.AnthropicProperties;
import com.axhub.backend.llm.AnthropicModels.Message;
import com.axhub.backend.llm.AnthropicModels.MessagesRequest;
import com.axhub.backend.llm.AnthropicModels.MessagesResponse;

@Service
public class LlmService {

    private final WebClient anthropicWebClient;
    private final AnthropicProperties properties;

    public LlmService(WebClient anthropicWebClient, AnthropicProperties properties) {
        this.anthropicWebClient = anthropicWebClient;
        this.properties = properties;
    }

    public String chat(String userMessage) {
        MessagesRequest request = new MessagesRequest(
                properties.model(), properties.maxTokens(), List.of(new Message("user", userMessage)));

        MessagesResponse response = anthropicWebClient
                .post()
                .uri("/v1/messages")
                .bodyValue(request)
                .retrieve()
                .bodyToMono(MessagesResponse.class)
                .block();

        if (response == null || response.content() == null || response.content().isEmpty()) {
            return "";
        }
        return response.content().get(0).text();
    }
}
