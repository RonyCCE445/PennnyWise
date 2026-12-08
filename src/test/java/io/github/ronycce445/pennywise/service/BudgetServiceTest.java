
package io.github.ronycce445.pennywise.service;

import io.github.ronycce445.pennywise.dto.BudgetRequest;
import io.github.ronycce445.pennywise.dto.BudgetResponse;
import io.github.ronycce445.pennywise.entity.Budget;
import io.github.ronycce445.pennywise.entity.Category;
import io.github.ronycce445.pennywise.enums.TransactionType;
import io.github.ronycce445.pennywise.exception.BudgetNotFoundException;
import io.github.ronycce445.pennywise.exception.CategoryNotFoundException;
import io.github.ronycce445.pennywise.repository.BudgetRepository;
import io.github.ronycce445.pennywise.repository.CategoryRepository;
import io.github.ronycce445.pennywise.repository.TransactionRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BudgetServiceTest {

    @Mock
    private BudgetRepository budgetRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private BudgetService budgetService;

    @Test
    void shouldCreateOverallBudget() {
        BudgetRequest request = new BudgetRequest();
        request.setAmount(new BigDecimal("20000"));
        request.setMonth(LocalDate.of(2026, 12, 15));

        when(budgetRepository.existsByMonthAndCategoryIsNull(
                LocalDate.of(2026, 12, 1))).thenReturn(false);

        when(transactionRepository.calculateTotalExpenses(
                LocalDate.of(2026, 12, 1),
                LocalDate.of(2027, 1, 1)))
                .thenReturn(new BigDecimal("3500"));

        when(budgetRepository.save(any(Budget.class)))
                .thenAnswer(invocation -> {
                    Budget saved = invocation.getArgument(0);
                    saved.setId(1L);
                    return saved;
                });

        BudgetResponse response = budgetService.createBudget(request);

        assertEquals(1L, response.getId());
        assertEquals(new BigDecimal("20000"), response.getAmount());
        assertEquals(LocalDate.of(2026, 12, 1), response.getMonth());
        assertEquals(new BigDecimal("3500"), response.getSpent());
        assertEquals(new BigDecimal("16500"), response.getRemaining());
        assertEquals(new BigDecimal("17.50"), response.getPercentageUsed());

        verify(budgetRepository).save(any(Budget.class));
    }

    @Test
    void shouldCreateCategoryBudget() {
        BudgetRequest request = new BudgetRequest();
        request.setAmount(new BigDecimal("5000"));
        request.setMonth(LocalDate.of(2026, 12, 1));
        request.setCategoryId(10L);

        Category category = mock(Category.class);

        when(categoryRepository.findById(10L))
                .thenReturn(Optional.of(category));
        when(category.getType()).thenReturn(TransactionType.EXPENSE);
        when(category.getId()).thenReturn(10L);
        when(category.getName()).thenReturn("Food");

        when(budgetRepository.existsByMonthAndCategoryId(
                LocalDate.of(2026, 12, 1), 10L)).thenReturn(false);

        when(transactionRepository.calculateCategoryExpenses(
                10L,
                LocalDate.of(2026, 12, 1),
                LocalDate.of(2027, 1, 1)))
                .thenReturn(new BigDecimal("1500"));

        when(budgetRepository.save(any(Budget.class)))
                .thenAnswer(invocation -> {
                    Budget saved = invocation.getArgument(0);
                    saved.setId(2L);
                    return saved;
                });

        BudgetResponse response = budgetService.createBudget(request);

        assertEquals(2L, response.getId());
        assertEquals(10L, response.getCategoryId());
        assertEquals("Food", response.getCategoryName());
        assertEquals(new BigDecimal("1500"), response.getSpent());
        assertEquals(new BigDecimal("3500"), response.getRemaining());
        assertEquals(new BigDecimal("30.00"), response.getPercentageUsed());
    }

    @Test
    void shouldRejectBudgetForIncomeCategory() {
        BudgetRequest request = new BudgetRequest();
        request.setAmount(new BigDecimal("5000"));
        request.setMonth(LocalDate.of(2026, 12, 1));
        request.setCategoryId(10L);

        Category category = mock(Category.class);

        when(categoryRepository.findById(10L))
                .thenReturn(Optional.of(category));
        when(category.getType()).thenReturn(TransactionType.INCOME);

        assertThrows(
                IllegalArgumentException.class,
                () -> budgetService.createBudget(request)
        );

        verify(budgetRepository, never()).save(any(Budget.class));
    }

    @Test
    void shouldRejectDuplicateOverallBudget() {
        BudgetRequest request = new BudgetRequest();
        request.setAmount(new BigDecimal("20000"));
        request.setMonth(LocalDate.of(2026, 12, 1));

        when(budgetRepository.existsByMonthAndCategoryIsNull(
                LocalDate.of(2026, 12, 1))).thenReturn(true);

        assertThrows(
                IllegalArgumentException.class,
                () -> budgetService.createBudget(request)
        );

        verify(budgetRepository, never()).save(any(Budget.class));
    }

    @Test
    void shouldThrowExceptionWhenCategoryDoesNotExistDuringCreation() {
        BudgetRequest request = new BudgetRequest();
        request.setAmount(new BigDecimal("5000"));
        request.setMonth(LocalDate.of(2026, 12, 1));
        request.setCategoryId(999L);

        when(categoryRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                CategoryNotFoundException.class,
                () -> budgetService.createBudget(request)
        );

        verify(budgetRepository, never()).save(any(Budget.class));
    }

    @Test
    void shouldUpdateExistingBudget() {
        BudgetRequest request = new BudgetRequest();
        request.setAmount(new BigDecimal("25000"));
        request.setMonth(LocalDate.of(2026, 12, 20));

        Budget existing = new Budget();
        existing.setId(1L);
        existing.setAmount(new BigDecimal("20000"));
        existing.setMonth(LocalDate.of(2026, 12, 1));

        when(budgetRepository.findById(1L))
                .thenReturn(Optional.of(existing));
        when(budgetRepository.existsByMonthAndCategoryIsNullAndIdNot(
                LocalDate.of(2026, 12, 1), 1L)).thenReturn(false);
        when(transactionRepository.calculateTotalExpenses(
                LocalDate.of(2026, 12, 1),
                LocalDate.of(2027, 1, 1)))
                .thenReturn(new BigDecimal("5000"));
        when(budgetRepository.save(existing)).thenReturn(existing);

        BudgetResponse response = budgetService.updateBudget(1L, request);

        assertEquals(new BigDecimal("25000"), response.getAmount());
        assertEquals(LocalDate.of(2026, 12, 1), response.getMonth());
        assertEquals(new BigDecimal("20000"), response.getRemaining());

        verify(budgetRepository).save(existing);
    }

    @Test
    void shouldThrowExceptionWhenUpdatingNonExistingBudget() {
        BudgetRequest request = new BudgetRequest();

        when(budgetRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                BudgetNotFoundException.class,
                () -> budgetService.updateBudget(999L, request)
        );

        verify(budgetRepository, never()).save(any(Budget.class));
    }

    @Test
    void shouldRejectDuplicateBudgetDuringUpdate() {
        BudgetRequest request = new BudgetRequest();
        request.setAmount(new BigDecimal("25000"));
        request.setMonth(LocalDate.of(2026, 12, 1));

        Budget existing = new Budget();
        existing.setId(1L);

        when(budgetRepository.findById(1L))
                .thenReturn(Optional.of(existing));
        when(budgetRepository.existsByMonthAndCategoryIsNullAndIdNot(
                LocalDate.of(2026, 12, 1), 1L)).thenReturn(true);

        assertThrows(
                IllegalArgumentException.class,
                () -> budgetService.updateBudget(1L, request)
        );

        verify(budgetRepository, never()).save(any(Budget.class));
    }

    @Test
    void shouldReturnBudgetsForMonth() {
        LocalDate month = LocalDate.of(2026, 12, 15);

        Budget budget = new Budget();
        budget.setId(1L);
        budget.setAmount(new BigDecimal("20000"));
        budget.setMonth(LocalDate.of(2026, 12, 1));

        when(budgetRepository.findAllByMonth(LocalDate.of(2026, 12, 1)))
                .thenReturn(List.of(budget));
        when(transactionRepository.calculateTotalExpenses(
                LocalDate.of(2026, 12, 1),
                LocalDate.of(2027, 1, 1)))
                .thenReturn(new BigDecimal("4000"));

        List<BudgetResponse> response = budgetService.getBudgetsByMonth(month);

        assertEquals(1, response.size());
        assertEquals(new BigDecimal("4000"), response.get(0).getSpent());
        assertEquals(new BigDecimal("16000"), response.get(0).getRemaining());
    }

    @Test
    void shouldReturnBudgetById() {
        Budget budget = new Budget();
        budget.setId(1L);
        budget.setAmount(new BigDecimal("10000"));
        budget.setMonth(LocalDate.of(2026, 12, 1));

        when(budgetRepository.findById(1L))
                .thenReturn(Optional.of(budget));
        when(transactionRepository.calculateTotalExpenses(
                LocalDate.of(2026, 12, 1),
                LocalDate.of(2027, 1, 1)))
                .thenReturn(new BigDecimal("2000"));

        BudgetResponse response = budgetService.getBudgetById(1L);

        assertEquals(1L, response.getId());
        assertEquals(new BigDecimal("8000"), response.getRemaining());
    }

    @Test
    void shouldThrowExceptionWhenBudgetDoesNotExist() {
        when(budgetRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                BudgetNotFoundException.class,
                () -> budgetService.getBudgetById(999L)
        );
    }

    @Test
    void shouldDeleteExistingBudget() {
        Budget budget = new Budget();
        budget.setId(1L);

        when(budgetRepository.findById(1L))
                .thenReturn(Optional.of(budget));

        budgetService.deleteBudget(1L);

        verify(budgetRepository).delete(budget);
    }

    @Test
    void shouldThrowExceptionWhenDeletingNonExistingBudget() {
        when(budgetRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                BudgetNotFoundException.class,
                () -> budgetService.deleteBudget(999L)
        );

        verify(budgetRepository, never()).delete(any(Budget.class));
    }
}
