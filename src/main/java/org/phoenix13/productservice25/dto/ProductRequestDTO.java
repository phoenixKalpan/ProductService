package org.phoenix13.productservice25.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record ProductRequestDTO(
        @NotBlank String name,
        String description,
        @NotBlank String category,
        String imageUrl,
        @NotNull @PositiveOrZero BigDecimal price) {
}
