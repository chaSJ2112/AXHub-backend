package com.axhub.backend.product;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class ProductRepository {

    private final JdbcTemplate jdbcTemplate;

    public ProductRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public long count() {
        Long count = jdbcTemplate.queryForObject("SELECT count(*) FROM products", Long.class);
        return count == null ? 0 : count;
    }

    public Set<String> existingIds() {
        return new HashSet<>(jdbcTemplate.queryForList("SELECT id FROM products", String.class));
    }

    public void insert(Product product, float[] embedding) {
        jdbcTemplate.update(
                """
                INSERT INTO products
                    (id, title, price, rating, rating_count, category, store, description, features, image_url, embedding)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?::vector)
                ON CONFLICT (id) DO NOTHING
                """,
                product.id(),
                product.title(),
                product.price(),
                product.rating(),
                product.ratingCount(),
                product.category(),
                product.store(),
                product.description(),
                product.features() == null ? null : String.join("; ", product.features()),
                product.imageUrl(),
                toVectorLiteral(embedding));
    }

    public List<ProductMatch> search(float[] queryEmbedding, int limit) {
        String vector = toVectorLiteral(queryEmbedding);
        return jdbcTemplate.query(
                """
                SELECT id, title, price, rating, rating_count, category, store, description, features, image_url,
                       1 - (embedding <=> ?::vector) AS similarity
                FROM products
                ORDER BY embedding <=> ?::vector
                LIMIT ?
                """,
                (rs, rowNum) -> new ProductMatch(
                        new Product(
                                rs.getString("id"),
                                rs.getString("title"),
                                rs.getBigDecimal("price"),
                                rs.getBigDecimal("rating") == null ? null : rs.getBigDecimal("rating").doubleValue(),
                                rs.getObject("rating_count", Integer.class),
                                rs.getString("category"),
                                rs.getString("store"),
                                rs.getString("description"),
                                splitFeatures(rs.getString("features")),
                                rs.getString("image_url")),
                        rs.getDouble("similarity")),
                vector,
                vector,
                limit);
    }

    private static List<String> splitFeatures(String features) {
        if (features == null || features.isBlank()) {
            return List.of();
        }
        return List.of(features.split("; "));
    }

    private static String toVectorLiteral(float[] embedding) {
        StringBuilder sb = new StringBuilder(embedding.length * 8 + 2);
        sb.append('[');
        for (int i = 0; i < embedding.length; i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(embedding[i]);
        }
        sb.append(']');
        return sb.toString();
    }
}
