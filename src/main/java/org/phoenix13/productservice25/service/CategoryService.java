package org.phoenix13.productservice25.service;

import org.phoenix13.productservice25.dto.CategoryDTO;
import org.phoenix13.productservice25.exception.NotFoundException;
import org.phoenix13.productservice25.model.Category;
import org.phoenix13.productservice25.repository.CategoryRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Transactional(readOnly = true)
    public List<CategoryDTO> getAllCategories() {
        return categoryRepository.findAll(Sort.by("name")).stream().map(CategoryService::toDto).toList();
    }

    @Transactional(readOnly = true)
    public CategoryDTO getCategory(long id) {
        return categoryRepository.findById(id)
                .map(CategoryService::toDto)
                .orElseThrow(() -> new NotFoundException("Category " + id + " not found"));
    }

    private static CategoryDTO toDto(Category category) {
        return new CategoryDTO(category.getId(), category.getName(), category.getDescription());
    }
}
