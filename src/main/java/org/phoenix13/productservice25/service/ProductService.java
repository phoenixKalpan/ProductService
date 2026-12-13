package org.phoenix13.productservice25.service;

import org.phoenix13.productservice25.dto.ProductPageDTO;
import org.phoenix13.productservice25.dto.ProductRequestDTO;
import org.phoenix13.productservice25.dto.ProductResponseDTO;

/**
 * Two implementations exist; property product.source selects one:
 * db (own MySQL catalogue, default) or fakestore (external Fake Store API).
 */
public interface ProductService {

    ProductResponseDTO getProduct(long id);

    ProductPageDTO getProducts(int page, int size);

    ProductResponseDTO createProduct(ProductRequestDTO request);

    ProductResponseDTO updateProduct(long id, ProductRequestDTO request);

    void deleteProduct(long id);
}
