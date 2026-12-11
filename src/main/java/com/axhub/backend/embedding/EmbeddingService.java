package com.axhub.backend.embedding;

import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.axhub.backend.config.VoyageProperties;
import com.axhub.backend.embedding.VoyageModels.EmbeddingData;
import com.axhub.backend.embedding.VoyageModels.EmbeddingRequest;
import com.axhub.backend.embedding.VoyageModels.EmbeddingResponse;

@Service
public class EmbeddingService {

    private final WebClient voyageWebClient;
    private final VoyageProperties properties;

    public EmbeddingService(WebClient voyageWebClient, VoyageProperties properties) {
        this.voyageWebClient = voyageWebClient;
        this.properties = properties;
    }

    public List<float[]> embed(List<String> texts) {
        EmbeddingRequest request = new EmbeddingRequest(texts, properties.model(), properties.outputDimension());

        EmbeddingResponse response = voyageWebClient
                .post()
                .uri("/v1/embeddings")
                .bodyValue(request)
                .retrieve()
                .bodyToMono(EmbeddingResponse.class)
                .block();

        if (response == null || response.data() == null) {
            return List.of();
        }
        return response.data().stream()
                .sorted(Comparator.comparingInt(EmbeddingData::index))
                .map(EmbeddingData::embedding)
                .toList();
    }

    public float[] embedOne(String text) {
        return embed(List.of(text)).get(0);
    }
}
