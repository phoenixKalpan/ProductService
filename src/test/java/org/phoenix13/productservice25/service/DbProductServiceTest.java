package org.phoenix13.productservice25.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.phoenix13.productservice25.dto.ProductRequestDTO;
import org.phoenix13.productservice25.dto.ProductResponseDTO;
import org.phoenix13.productservice25.exception.NotFoundException;
import org.phoenix13.productservice25.model.Category;
import org.phoenix13.productservice25.model.Product;
import org.phoenix13.productservice25.repository.CategoryRepository;
import org.phoenix13.productservice25.repository.ProductRepository;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DbProductServiceTest {

    private ProductRepository productRepository;
    private CategoryRepository categoryRepository;
    private DbProductService service;

    @BeforeEach
    void setUp() {
        productRepository = mock(ProductRepository.class);
        categoryRepository = mock(CategoryRepository.class);
        service = new DbProductService(productRepository, categoryRepository);
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));
        when(categoryRepository.save(any(Category.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void getProductThrowsNotFoundForUnknownId() {
        when(productRepository.findWithCategoryById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getProduct(99L)).isInstanceOf(NotFoundException.class);
    }

    @Test
    void createReusesExistingCategoryIgnoringCase() {
        Category electronics = category("Electronics");
        when(categoryRepository.findByNameIgnoreCase("electronics")).thenReturn(Optional.of(electronics));

        ProductResponseDTO created = service.createProduct(request("Phone", "electronics", "19999.00"));

        assertThat(created.category()).isEqualTo("Electronics");
        assertThat(created.price()).isEqualByComparingTo("19999.00");
        verify(categoryRepository, never()).save(any());
    }

    @Test
    void createMakesNewCategoryWhenMissing() {
        when(categoryRepository.findByNameIgnoreCase("Books")).thenReturn(Optional.empty());

        ProductResponseDTO created = service.createProduct(request("Novel", "Books", "299.50"));

        assertThat(created.category()).isEqualTo("Books");
        verify(categoryRepository).save(any(Category.class));
    }

    @Test
    void updateChangesFieldsOfExistingProduct() {
        Product existing = new Product();
        existing.setId(5L);
        existing.setName("Old");
        existing.setPrice(new BigDecimal("10.00"));
        existing.setCategory(category("Books"));
        when(productRepository.findWithCategoryById(5L)).thenReturn(Optional.of(existing));
        when(categoryRepository.findByNameIgnoreCase("Books")).thenReturn(Optional.of(existing.getCategory()));

        ProductResponseDTO updated = service.updateProduct(5L, request("New", "Books", "12.00"));

        assertThat(updated.id()).isEqualTo(5L);
        assertThat(updated.name()).isEqualTo("New");
        assertThat(updated.price()).isEqualByComparingTo("12.00");
    }

    @Test
    void updateOfUnknownProductThrowsNotFound() {
        when(productRepository.findWithCategoryById(5L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.updateProduct(5L, request("New", "Books", "12.00")))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void deleteOfUnknownProductThrowsNotFound() {
        when(productRepository.existsById(7L)).thenReturn(false);

        assertThatThrownBy(() -> service.deleteProduct(7L)).isInstanceOf(NotFoundException.class);
        verify(productRepository, never()).deleteById(any());
    }

    private static ProductRequestDTO request(String name, String category, String price) {
        return new ProductRequestDTO(name, "desc", category, null, new BigDecimal(price));
    }

    private static Category category(String name) {
        Category category = new Category();
        category.setName(name);
        return category;
    }
}
