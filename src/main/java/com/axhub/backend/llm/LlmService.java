package com.axhub.backend.llm;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.axhub.backend.config.AxhubProperties;
import com.axhub.backend.llm.AxhubModels.ContentBlock;
import com.axhub.backend.llm.AxhubModels.Message;
import com.axhub.backend.llm.AxhubModels.MessagesRequest;
import com.axhub.backend.llm.AxhubModels.MessagesResponse;

@Service
public class LlmService {

    private final WebClient axhubWebClient;
    private final AxhubProperties properties;

    public LlmService(WebClient axhubWebClient, AxhubProperties properties) {
        this.axhubWebClient = axhubWebClient;
        this.properties = properties;
    }

    public String chat(String userMessage) {
        return complete(null, userMessage);
    }

    public String answerWithContext(String system, String question) {
        return complete(system, question);
    }

    private String complete(String system, String userMessage) {
        MessagesRequest request = new MessagesRequest(
                properties.model(),
                properties.maxTokens(),
                system,
                List.of(new Message("user", userMessage)));

        MessagesResponse response = axhubWebClient
                .post()
                .uri("/v1/messages")
                .bodyValue(request)
                .retrieve()
                .bodyToMono(MessagesResponse.class)
                .block();

        if (response == null || response.content() == null) {
            return "";
        }
        return response.content().stream()
                .filter(block -> "text".equals(block.type()))
                .map(ContentBlock::text)
                .findFirst()
                .orElse("");
    }
}
