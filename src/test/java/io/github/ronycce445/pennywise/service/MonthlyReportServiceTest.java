package io.github.ronycce445.pennywise.service;

import io.github.ronycce445.pennywise.repository.BudgetRepository;
import io.github.ronycce445.pennywise.repository.TransactionRepository;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import io.github.ronycce445.pennywise.dto.MonthlyReportResponse;
import io.github.ronycce445.pennywise.entity.Budget;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
public class MonthlyReportServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private BudgetRepository budgetRepository;

    @InjectMocks
    private MonthlyReportService monthlyReportService;


    @Test
    void shouldGenerateMonthlyReport() {

        // Arrange
        LocalDate startDate = LocalDate.of(2026, 12, 1);
        LocalDate endDate = startDate.plusMonths(1);

        when(transactionRepository.calculateTotalIncome(startDate, endDate))
                .thenReturn(new BigDecimal("45000.00"));

        when(transactionRepository.calculateTotalExpenses(startDate, endDate))
                .thenReturn(new BigDecimal("3500.00"));

        when(transactionRepository.findCategoryWiseExpenses(startDate, endDate))
                .thenReturn(Collections.singletonList(
                        new Object[]{
                                3L,
                                "Food",
                                new BigDecimal("3500.00")
                        }
                ));

        Budget budget = new Budget();
        budget.setAmount(new BigDecimal("20000.00"));

        when(budgetRepository.findByMonthAndCategoryIsNull(startDate))
                .thenReturn(Optional.of(budget));

        // Act
        MonthlyReportResponse response =
                monthlyReportService.generateMonthlyReport(startDate);

        // Assert
        assertEquals(new BigDecimal("45000.00"), response.getTotalIncome());
        assertEquals(new BigDecimal("3500.00"), response.getTotalExpenses());
        assertEquals(new BigDecimal("41500.00"), response.getBalance());

        assertNotNull(response.getBudget());
        assertEquals(new BigDecimal("16500.00"), response.getBudget().getRemaining());
        assertEquals(new BigDecimal("17.50"), response.getBudget().getPercentageUsed());

        assertNotNull(response.getHighestSpendingCategory());
        assertEquals("Food", response.getHighestSpendingCategory().getCategoryName());
    }

    @Test
    void shouldReturnEmptyReportWhenNoTransactionsExist() {

        // Arrange
        LocalDate startDate = LocalDate.of(2026, 11, 1);
        LocalDate endDate = startDate.plusMonths(1);

        when(transactionRepository.calculateTotalIncome(startDate, endDate))
                .thenReturn(BigDecimal.ZERO);

        when(transactionRepository.calculateTotalExpenses(startDate, endDate))
                .thenReturn(BigDecimal.ZERO);

        when(transactionRepository.findCategoryWiseExpenses(startDate, endDate))
                .thenReturn(Collections.emptyList());

        when(budgetRepository.findByMonthAndCategoryIsNull(startDate))
                .thenReturn(Optional.empty());

        // Act
        MonthlyReportResponse response =
                monthlyReportService.generateMonthlyReport(startDate);

        // Assert
        assertEquals(BigDecimal.ZERO, response.getTotalIncome());
        assertEquals(BigDecimal.ZERO, response.getTotalExpenses());
        assertEquals(BigDecimal.ZERO, response.getBalance());

        assertNull(response.getBudget());
        assertNull(response.getHighestSpendingCategory());
    }

    @Test
    void shouldCalculateNegativeRemainingWhenBudgetIsExceeded() {

        // Arrange
        LocalDate startDate = LocalDate.of(2026, 12, 1);
        LocalDate endDate = startDate.plusMonths(1);

        when(transactionRepository.calculateTotalIncome(startDate, endDate))
                .thenReturn(new BigDecimal("30000.00"));

        when(transactionRepository.calculateTotalExpenses(startDate, endDate))
                .thenReturn(new BigDecimal("25000.00"));

        when(transactionRepository.findCategoryWiseExpenses(startDate, endDate))
                .thenReturn(Collections.emptyList());

        Budget budget = new Budget();
        budget.setAmount(new BigDecimal("20000.00"));

        when(budgetRepository.findByMonthAndCategoryIsNull(startDate))
                .thenReturn(Optional.of(budget));

        // Act
        MonthlyReportResponse response =
                monthlyReportService.generateMonthlyReport(startDate);

        // Assert
        assertEquals(new BigDecimal("5000.00"), response.getBalance());
        assertEquals(new BigDecimal("-5000.00"), response.getBudget().getRemaining());
        assertEquals(new BigDecimal("125.00"), response.getBudget().getPercentageUsed());
    }
}
