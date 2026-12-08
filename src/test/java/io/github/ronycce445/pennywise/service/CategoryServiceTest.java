
package io.github.ronycce445.pennywise.service;

import io.github.ronycce445.pennywise.entity.Category;
import io.github.ronycce445.pennywise.enums.TransactionType;
import io.github.ronycce445.pennywise.exception.CategoryInUseException;
import io.github.ronycce445.pennywise.exception.CategoryNotFoundException;
import io.github.ronycce445.pennywise.exception.CategoryTypeChangeException;
import io.github.ronycce445.pennywise.repository.CategoryRepository;
import io.github.ronycce445.pennywise.repository.TransactionRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private CategoryService categoryService;


    @Test
    void shouldCreateCategory() {
        // Arrange
        Category category = mock(Category.class);

        when(category.getName()).thenReturn("Food");
        when(category.getType()).thenReturn(TransactionType.EXPENSE);

        when(categoryRepository.save(category))
                .thenReturn(category);

        // Act
        Category response = categoryService.createCategory(category);

        // Assert
        assertSame(category, response);
        assertEquals("Food", response.getName());
        assertEquals(TransactionType.EXPENSE, response.getType());

        verify(categoryRepository).save(category);
    }
    @Test
    void shouldReturnAllCategories() {
        // Arrange
        Category food = mock(Category.class);
        Category salary = mock(Category.class);

        when(categoryRepository.findAll())
                .thenReturn(List.of(food, salary));

        // Act
        List<Category> response = categoryService.getAllCategories();

        // Assert
        assertEquals(2, response.size());
        assertSame(food, response.get(0));
        assertSame(salary, response.get(1));

        verify(categoryRepository).findAll();
    }

    @Test
    void shouldReturnCategoryWhenIdExists() {
        // Arrange
        Category category = mock(Category.class);

        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(category));

        // Act
        Category response = categoryService.getCategoryById(1L);

        // Assert
        assertSame(category, response);
        verify(categoryRepository).findById(1L);
    }

    @Test
    void shouldThrowExceptionWhenCategoryDoesNotExist() {
        // Arrange
        when(categoryRepository.findById(999L))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(
                CategoryNotFoundException.class,
                () -> categoryService.getCategoryById(999L)
        );
    }

    @Test
    void shouldUpdateExistingCategory() {
        // Arrange
        Category existing = mock(Category.class);
        Category updated = mock(Category.class);

        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(existing));

        when(updated.getName()).thenReturn("Dining");
        when(updated.getType()).thenReturn(TransactionType.EXPENSE);
        when(updated.getDescription()).thenReturn("Restaurant and dining expenses");

        when(categoryRepository.save(existing))
                .thenReturn(existing);

        // Act
        Category response = categoryService.updateCategory(1L, updated);

        // Assert
        verify(existing).setName("Dining");
        verify(existing).setType(TransactionType.EXPENSE);
        verify(existing).setDescription("Restaurant and dining expenses");

        assertSame(existing, response);
        verify(categoryRepository).save(existing);
    }

    @Test
    void shouldThrowExceptionWhenUpdatingNonExistingCategory() {
        // Arrange
        Category updated = mock(Category.class);

        when(categoryRepository.findById(999L))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(
                CategoryNotFoundException.class,
                () -> categoryService.updateCategory(999L, updated)
        );

        verify(categoryRepository, never()).save(any(Category.class));
    }

    @Test
    void shouldDeleteCategoryWhenNotInUse() {
        // Arrange
        Category category = mock(Category.class);

        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(category));

        when(transactionRepository.existsByCategoryId(1L))
                .thenReturn(false);

        // Act
        categoryService.deleteCategory(1L);

        // Assert
        verify(transactionRepository).existsByCategoryId(1L);
        verify(categoryRepository).delete(category);
    }

    @Test
    void shouldThrowExceptionWhenDeletingCategoryInUse() {
        // Arrange
        Category category = mock(Category.class);

        when(categoryRepository.findById(3L))
                .thenReturn(Optional.of(category));

        when(transactionRepository.existsByCategoryId(3L))
                .thenReturn(true);

        // Act & Assert
        assertThrows(
                CategoryInUseException.class,
                () -> categoryService.deleteCategory(3L)
        );

        verify(categoryRepository, never()).delete(any(Category.class));
    }

    @Test
    void shouldThrowExceptionWhenDeletingNonExistingCategory() {
        // Arrange
        when(categoryRepository.findById(999L))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(
                CategoryNotFoundException.class,
                () -> categoryService.deleteCategory(999L)
        );

        verify(transactionRepository, never()).existsByCategoryId(999L);
        verify(categoryRepository, never()).delete(any(Category.class));
    }

    @Test
    void shouldThrowExceptionWhenChangingTypeOfCategoryInUse() {
        Category existing = mock(Category.class);
        Category updated = mock(Category.class);

        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(existing));

        when(existing.getType()).thenReturn(TransactionType.EXPENSE);
        when(updated.getType()).thenReturn(TransactionType.INCOME);

        when(transactionRepository.existsByCategoryId(1L))
                .thenReturn(true);

        assertThrows(
                CategoryTypeChangeException.class,
                () -> categoryService.updateCategory(1L, updated)
        );

        verify(categoryRepository, never()).save(any(Category.class));
    }

    @Test
    void shouldAllowChangingTypeWhenCategoryIsNotInUse() {
        Category existing = mock(Category.class);
        Category updated = mock(Category.class);

        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(existing));

        when(existing.getType()).thenReturn(TransactionType.EXPENSE);
        when(updated.getType()).thenReturn(TransactionType.INCOME);

        when(transactionRepository.existsByCategoryId(1L))
                .thenReturn(false);

        when(categoryRepository.save(existing))
                .thenReturn(existing);

        Category response = categoryService.updateCategory(1L, updated);

        verify(existing).setType(TransactionType.INCOME);
        verify(categoryRepository).save(existing);

        assertSame(existing, response);
    }


}
