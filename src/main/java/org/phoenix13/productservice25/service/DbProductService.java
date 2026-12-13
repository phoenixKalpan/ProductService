package org.phoenix13.productservice25.service;

import org.phoenix13.productservice25.config.CacheConfig;
import org.phoenix13.productservice25.dto.ProductPageDTO;
import org.phoenix13.productservice25.dto.ProductRequestDTO;
import org.phoenix13.productservice25.dto.ProductResponseDTO;
import org.phoenix13.productservice25.exception.NotFoundException;
import org.phoenix13.productservice25.model.Category;
import org.phoenix13.productservice25.model.Product;
import org.phoenix13.productservice25.repository.CategoryRepository;
import org.phoenix13.productservice25.repository.ProductRepository;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@ConditionalOnProperty(name = "product.source", havingValue = "db", matchIfMissing = true)
public class DbProductService implements ProductService {

    static final int MAX_PAGE_SIZE = 100;

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public DbProductService(ProductRepository productRepository, CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    // Cache-aside: Redis is checked first; on a miss the DB is read and the result cached.
    @Override
    @Transactional(readOnly = true)
    @Cacheable(cacheNames = CacheConfig.PRODUCTS, key = "#id")
    public ProductResponseDTO getProduct(long id) {
        return productRepository.findWithCategoryById(id)
                .map(ProductMapper::toResponse)
                .orElseThrow(() -> notFound(id));
    }

    @Override
    @Transactional(readOnly = true)
    public ProductPageDTO getProducts(int page, int size) {
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        int safePage = Math.max(page, 0);
        Page<Product> result = productRepository.findAllBy(PageRequest.of(safePage, safeSize, Sort.by("id")));
        return new ProductPageDTO(
                result.getContent().stream().map(ProductMapper::toResponse).toList(),
                result.getNumber(), result.getSize(), result.getTotalElements(), result.getTotalPages());
    }

    @Override
    @Transactional
    public ProductResponseDTO createProduct(ProductRequestDTO request) {
        Product product = new Product();
        apply(product, request);
        return ProductMapper.toResponse(productRepository.save(product));
    }

    // CachePut keeps the cache in step with the database after an update.
    @Override
    @Transactional
    @CachePut(cacheNames = CacheConfig.PRODUCTS, key = "#id")
    public ProductResponseDTO updateProduct(long id, ProductRequestDTO request) {
        Product product = productRepository.findWithCategoryById(id).orElseThrow(() -> notFound(id));
        apply(product, request);
        return ProductMapper.toResponse(productRepository.save(product));
    }

    @Override
    @Transactional
    @CacheEvict(cacheNames = CacheConfig.PRODUCTS, key = "#id")
    public void deleteProduct(long id) {
        if (!productRepository.existsById(id)) {
            throw notFound(id);
        }
        productRepository.deleteById(id);
    }

    private void apply(Product product, ProductRequestDTO request) {
        product.setName(request.name());
        product.setDescription(request.description());
        product.setImageUrl(request.imageUrl());
        product.setPrice(request.price());
        product.setCategory(findOrCreateCategory(request.category()));
    }

    private Category findOrCreateCategory(String name) {
        String trimmed = name.trim();
        return categoryRepository.findByNameIgnoreCase(trimmed).orElseGet(() -> {
            Category category = new Category();
            category.setName(trimmed);
            return categoryRepository.save(category);
        });
    }

    private static NotFoundException notFound(long id) {
        return new NotFoundException("Product " + id + " not found");
    }
}
