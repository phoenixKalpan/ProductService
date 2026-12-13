package org.phoenix13.productservice25.dto;

import java.util.List;

public record ProductPageDTO(List<ProductResponseDTO> items, int page, int size, long totalItems, int totalPages) {
}
