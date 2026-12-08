package io.github.ronycce445.pennywise.service;

import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import io.github.ronycce445.pennywise.dto.MonthlyReportResponse;
import io.github.ronycce445.pennywise.dto.MonthlyBudgetSummary;
import io.github.ronycce445.pennywise.dto.CategorySpendingSummary;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReportExportServiceTest {

    @Mock
    private MonthlyReportService monthlyReportService;

    @InjectMocks
    private ReportExportService reportExportService;


    @Test
    void shouldGenerateMonthlyReportCsv() {

        // Arrange
        LocalDate month = LocalDate.of(2026, 12, 1);

        MonthlyReportResponse report = new MonthlyReportResponse();
        report.setMonth(month);
        report.setTotalIncome(new BigDecimal("45000.00"));
        report.setTotalExpenses(new BigDecimal("3500.00"));
        report.setBalance(new BigDecimal("41500.00"));

        MonthlyBudgetSummary budget = new MonthlyBudgetSummary();
        budget.setLimit(new BigDecimal("20000.00"));
        budget.setSpent(new BigDecimal("3500.00"));
        budget.setRemaining(new BigDecimal("16500.00"));
        budget.setPercentageUsed(new BigDecimal("17.50"));

        report.setBudget(budget);

        CategorySpendingSummary category = new CategorySpendingSummary();
        category.setCategoryName("Food");
        category.setAmount(new BigDecimal("3500.00"));

        report.setHighestSpendingCategory(category);

        when(monthlyReportService.generateMonthlyReport(month))
                .thenReturn(report);

        // Act
        String csv = reportExportService.generateMonthlyReportCsv(month);

        // Assert
        assertEquals(true, csv.contains("Total Income,45000.00"));
        assertEquals(true, csv.contains("Total Expenses,3500.00"));
        assertEquals(true, csv.contains("Balance,41500.00"));
        assertEquals(true, csv.contains("Budget Remaining,16500.00"));
        assertEquals(true, csv.contains("Budget Used (%),17.50"));
        assertEquals(true, csv.contains("Highest Spending Category,Food"));
    }

    @Test
    void shouldGenerateCsvWithoutBudgetOrCategory() {

        // Arrange
        LocalDate month = LocalDate.of(2026, 11, 1);

        MonthlyReportResponse report = new MonthlyReportResponse();
        report.setMonth(month);
        report.setTotalIncome(BigDecimal.ZERO);
        report.setTotalExpenses(BigDecimal.ZERO);
        report.setBalance(BigDecimal.ZERO);

        report.setBudget(null);
        report.setHighestSpendingCategory(null);

        when(monthlyReportService.generateMonthlyReport(month))
                .thenReturn(report);

        // Act
        String csv = reportExportService.generateMonthlyReportCsv(month);

        // Assert
        assertEquals(true, csv.contains("Month,2026-11-01"));
        assertEquals(true, csv.contains("Total Income,0"));
        assertEquals(true, csv.contains("Total Expenses,0"));

        assertEquals(false, csv.contains("Budget Limit"));
        assertEquals(false, csv.contains("Highest Spending Category"));
    }

}