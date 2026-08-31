package com.example.ecommerce.category;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.ecommerce.category.CategoryDtos.CreateCategoryRequest;
import com.example.ecommerce.category.CategoryDtos.CategoryResponse;
import com.example.ecommerce.category.CategoryDtos.UpdateCategoryRequest;
import com.example.ecommerce.common.NotFoundException;

@Service
@Transactional
public class CategoryService {

    private final CategoryRepository repository;

    public CategoryService(CategoryRepository repository) {
        this.repository = repository;
    }

    public CategoryResponse create(CreateCategoryRequest request) {
        if (repository.existsByName(request.name())) {
            throw new IllegalArgumentException("Category name already exists: " + request.name());
        }
        Category category = new Category(request.name(), request.description());
        return CategoryResponse.from(repository.save(category));
    }

    @Transactional(readOnly = true)
    public CategoryResponse get(Long id) {
        return CategoryResponse.from(findOrThrow(id));
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> list() {
        return repository.findAll().stream().map(CategoryResponse::from).toList();
    }

    public CategoryResponse update(Long id, UpdateCategoryRequest request) {
        Category category = findOrThrow(id);
        if (!category.getName().equals(request.name()) && repository.existsByName(request.name())) {
            throw new IllegalArgumentException("Category name already exists: " + request.name());
        }
        category.setName(request.name());
        category.setDescription(request.description());
        return CategoryResponse.from(repository.save(category));
    }

    public void delete(Long id) {
        repository.delete(findOrThrow(id));
    }

    public Category findOrThrow(Long id) {
        return repository.findById(id).orElseThrow(() -> new NotFoundException("Category", id));
    }
}
