package io.github.ronycce445.pennywise.service;

import io.github.ronycce445.pennywise.entity.Category;
import io.github.ronycce445.pennywise.exception.CategoryInUseException;
import io.github.ronycce445.pennywise.exception.CategoryNotFoundException;
import io.github.ronycce445.pennywise.exception.CategoryTypeChangeException;
import io.github.ronycce445.pennywise.repository.CategoryRepository;
import org.springframework.stereotype.Service;
import io.github.ronycce445.pennywise.repository.TransactionRepository;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final TransactionRepository transactionRepository;

    public CategoryService(
            CategoryRepository categoryRepository,
            TransactionRepository transactionRepository) {
        this.categoryRepository = categoryRepository;
        this.transactionRepository = transactionRepository;
    }

    public Category createCategory(Category category) {
        return categoryRepository.save(category);
    }

    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    public Category getCategoryById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new CategoryNotFoundException(id));
    }

    public Category updateCategory(Long id, Category updatedCategory) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new CategoryNotFoundException(id));

        if (category.getType() != updatedCategory.getType()
                && transactionRepository.existsByCategoryId(id)) {
            throw new CategoryTypeChangeException(id);
        }

        category.setName(updatedCategory.getName());
        category.setType(updatedCategory.getType());
        category.setDescription(updatedCategory.getDescription());

        return categoryRepository.save(category);
    }

    public void deleteCategory(Long id) {

        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new CategoryNotFoundException(id));

        if (transactionRepository.existsByCategoryId(id)) {
            throw new CategoryInUseException(id);
        }

        categoryRepository.delete(category);
    }
}