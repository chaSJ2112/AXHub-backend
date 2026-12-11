package com.axhub.backend.product;

import java.util.List;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.axhub.backend.embedding.EmbeddingService;
import com.axhub.backend.llm.LlmService;

@RestController
public class ProductSearchController {

    private static final int SEARCH_LIMIT = 5;

    public record SearchRequest(String query) {}

    public record AskRequest(String question) {}

    public record AskResponse(String answer, List<Product> sources) {}

    private final EmbeddingService embeddingService;
    private final ProductRepository productRepository;
    private final LlmService llmService;

    public ProductSearchController(
            EmbeddingService embeddingService, ProductRepository productRepository, LlmService llmService) {
        this.embeddingService = embeddingService;
        this.productRepository = productRepository;
        this.llmService = llmService;
    }

    @PostMapping("/api/products/search")
    public List<ProductMatch> search(@RequestBody SearchRequest request) {
        float[] queryEmbedding = embeddingService.embedOne(request.query());
        return productRepository.search(queryEmbedding, SEARCH_LIMIT);
    }

    @PostMapping("/api/products/ask")
    public AskResponse ask(@RequestBody AskRequest request) {
        float[] queryEmbedding = embeddingService.embedOne(request.question());
        List<ProductMatch> matches = productRepository.search(queryEmbedding, SEARCH_LIMIT);

        String context = matches.stream()
                .map(m -> m.product().title() + " ($" + m.product().price() + ") - "
                        + m.product().description())
                .reduce("", (a, b) -> a + "\n\n" + b);

        String system = "You are a shopping assistant. Answer the user's question using only the product "
                + "information given below. If none of the products answer the question, say so honestly.\n\n"
                + context;

        String answer = llmService.answerWithContext(system, request.question());
        return new AskResponse(answer, matches.stream().map(ProductMatch::product).toList());
    }
}
