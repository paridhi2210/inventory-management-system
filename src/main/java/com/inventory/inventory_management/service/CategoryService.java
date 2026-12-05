
package com.inventory.inventory_management.service;

import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.inventory.inventory_management.dto.CategoryRequest;
import com.inventory.inventory_management.dto.CategoryResponse;
import com.inventory.inventory_management.entity.Category;
import com.inventory.inventory_management.repository.CategoryRepository;
import com.inventory.inventory_management.repository.ProductRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CategoryService {
    private final ProductRepository productRepository;

    private final CategoryRepository categoryRepository;

    public CategoryService(
        CategoryRepository categoryRepository,
        ProductRepository productRepository) {

    this.categoryRepository = categoryRepository;
    this.productRepository = productRepository;
}

    private CategoryResponse toResponse(Category category) {
        return new CategoryResponse(
                category.getId(),
                category.getName(),
                category.getDescription()
        );
    }

    // Create category
    public CategoryResponse createCategory(CategoryRequest request) {

        String name = request.getName().trim();

        if (categoryRepository.existsByNameIgnoreCase(name)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Category name already exists"
            );
        }

        Category category = new Category();
        category.setName(name);
        category.setDescription(request.getDescription());

        return toResponse(categoryRepository.save(category));
    }

    // Get all categories
    public List<CategoryResponse> getAllCategories() {
        return categoryRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // Get category by ID
    public Optional<CategoryResponse> getCategoryById(Long id) {
        return categoryRepository.findById(id)
                .map(this::toResponse);
    }

    // Update category
    public Optional<CategoryResponse> updateCategory(
            Long id, CategoryRequest request) {

        return categoryRepository.findById(id).map(category -> {

            String name = request.getName().trim();

            if (categoryRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Category name already exists"
                );
            }

            category.setName(name);
            category.setDescription(request.getDescription());

            return toResponse(categoryRepository.save(category));
        });
    }

    // Delete category
   public boolean deleteCategory(Long id) {

    if (!categoryRepository.existsById(id)) {
        return false;
    }

    if (productRepository.existsByCategory_Id(id)) {
        throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Cannot delete category because products are assigned to it"
        );
    }

    categoryRepository.deleteById(id);
    return true;
}
}
