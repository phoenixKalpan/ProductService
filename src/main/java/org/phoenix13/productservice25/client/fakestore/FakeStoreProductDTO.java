package org.phoenix13.productservice25.client.fakestore;

import java.math.BigDecimal;

// Shape of a product in the Fake Store API (https://fakestoreapi.com).
public record FakeStoreProductDTO(Long id, String title, String description, String category,
                                  String image, BigDecimal price) {
}
