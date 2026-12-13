package org.phoenix13.productservice25.dto;

import java.math.BigDecimal;

// Returned by the API and stored in the Redis cache (entities are never cached or returned directly).
public record ProductResponseDTO(Long id, String name, String description, String category,
                                 String imageUrl, BigDecimal price) {
}
