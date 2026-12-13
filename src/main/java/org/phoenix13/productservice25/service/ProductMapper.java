package org.phoenix13.productservice25.service;

import org.phoenix13.productservice25.dto.ProductResponseDTO;
import org.phoenix13.productservice25.model.Product;

final class ProductMapper {

    private ProductMapper() {
    }

    static ProductResponseDTO toResponse(Product product) {
        String category = product.getCategory() == null ? null : product.getCategory().getName();
        return new ProductResponseDTO(product.getId(), product.getName(), product.getDescription(),
                category, product.getImageUrl(), product.getPrice());
    }
}
