package com.axhub.backend.product;

import java.io.InputStream;
import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import com.axhub.backend.embedding.EmbeddingService;
import tools.jackson.databind.ObjectMapper;

@Component
public class ProductSeedLoader implements CommandLineRunner {

    private static final int BATCH_SIZE = 20;
    private static final long BATCH_DELAY_MILLIS = 25_000;

    private final ProductRepository productRepository;
    private final EmbeddingService embeddingService;
    private final ObjectMapper objectMapper;

    @Value("${seed.enabled:true}")
    private boolean seedEnabled;

    public ProductSeedLoader(
            ProductRepository productRepository, EmbeddingService embeddingService, ObjectMapper objectMapper) {
        this.productRepository = productRepository;
        this.embeddingService = embeddingService;
        this.objectMapper = objectMapper;
    }

    @Override
    public void run(String... args) throws Exception {
        if (!seedEnabled) {
            return;
        }

        List<Product> allProducts;
        try (InputStream in = new ClassPathResource("seed/fashion-products.json").getInputStream()) {
            allProducts = objectMapper.readValue(
                    in, objectMapper.getTypeFactory().constructCollectionType(List.class, Product.class));
        }

        Set<String> existingIds = productRepository.existingIds();
        List<Product> products = allProducts.stream().filter(p -> !existingIds.contains(p.id())).toList();
        if (products.isEmpty()) {
            return;
        }

        for (int start = 0; start < products.size(); start += BATCH_SIZE) {
            if (start > 0) {
                // Voyage AI free tier (no payment method) caps requests at 3 RPM.
                Thread.sleep(BATCH_DELAY_MILLIS);
            }
            List<Product> batch = products.subList(start, Math.min(start + BATCH_SIZE, products.size()));
            List<String> texts = batch.stream().map(Product::embeddingText).toList();
            List<float[]> embeddings = embeddingService.embed(texts);
            for (int i = 0; i < batch.size(); i++) {
                productRepository.insert(batch.get(i), embeddings.get(i));
            }
        }
    }
}
