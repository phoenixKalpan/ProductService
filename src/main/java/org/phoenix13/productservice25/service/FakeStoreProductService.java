package org.phoenix13.productservice25.service;

import org.phoenix13.productservice25.client.fakestore.FakeStoreClient;
import org.phoenix13.productservice25.client.fakestore.FakeStoreProductDTO;
import org.phoenix13.productservice25.config.CacheConfig;
import org.phoenix13.productservice25.dto.ProductPageDTO;
import org.phoenix13.productservice25.dto.ProductRequestDTO;
import org.phoenix13.productservice25.dto.ProductResponseDTO;
import org.phoenix13.productservice25.exception.NotFoundException;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Serves products from the external Fake Store API. Single-product reads are cached in Redis,
 * which avoids a slow network call on repeated lookups.
 * Note: Fake Store does not persist writes; it echoes them back.
 */
@Service
@ConditionalOnProperty(name = "product.source", havingValue = "fakestore")
public class FakeStoreProductService implements ProductService {

    private final FakeStoreClient client;

    public FakeStoreProductService(FakeStoreClient client) {
        this.client = client;
    }

    @Override
    @Cacheable(cacheNames = CacheConfig.PRODUCTS, key = "#id")
    public ProductResponseDTO getProduct(long id) {
        return client.getProduct(id)
                .map(FakeStoreProductService::toResponse)
                .orElseThrow(() -> new NotFoundException("Product " + id + " not found"));
    }

    @Override
    public ProductPageDTO getProducts(int page, int size) {
        // Fake Store has no server-side paging, so page in memory.
        List<ProductResponseDTO> all = client.getProducts().stream().map(FakeStoreProductService::toResponse).toList();
        int safeSize = Math.min(Math.max(size, 1), DbProductService.MAX_PAGE_SIZE);
        int safePage = Math.max(page, 0);
        int from = Math.min(safePage * safeSize, all.size());
        int to = Math.min(from + safeSize, all.size());
        int totalPages = (all.size() + safeSize - 1) / safeSize;
        return new ProductPageDTO(all.subList(from, to), safePage, safeSize, all.size(), totalPages);
    }

    @Override
    public ProductResponseDTO createProduct(ProductRequestDTO request) {
        return toResponse(client.createProduct(toFakeStore(null, request)));
    }

    @Override
    @CachePut(cacheNames = CacheConfig.PRODUCTS, key = "#id")
    public ProductResponseDTO updateProduct(long id, ProductRequestDTO request) {
        return toResponse(client.updateProduct(id, toFakeStore(id, request)));
    }

    @Override
    @CacheEvict(cacheNames = CacheConfig.PRODUCTS, key = "#id")
    public void deleteProduct(long id) {
        client.deleteProduct(id);
    }

    private static ProductResponseDTO toResponse(FakeStoreProductDTO p) {
        return new ProductResponseDTO(p.id(), p.title(), p.description(), p.category(), p.image(), p.price());
    }

    private static FakeStoreProductDTO toFakeStore(Long id, ProductRequestDTO r) {
        return new FakeStoreProductDTO(id, r.name(), r.description(), r.category(), r.imageUrl(), r.price());
    }
}
