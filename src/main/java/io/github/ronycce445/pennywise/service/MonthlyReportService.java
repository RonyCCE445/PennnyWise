package io.github.ronycce445.pennywise.service;

import io.github.ronycce445.pennywise.dto.MonthlyReportResponse;
import io.github.ronycce445.pennywise.repository.BudgetRepository;
import io.github.ronycce445.pennywise.repository.TransactionRepository;
import io.github.ronycce445.pennywise.dto.CategorySpendingSummary;

import io.github.ronycce445.pennywise.dto.MonthlyBudgetSummary;
import io.github.ronycce445.pennywise.entity.Budget;
import java.math.RoundingMode;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;


@Service
@RequiredArgsConstructor
public class MonthlyReportService {

    private final TransactionRepository transactionRepository;
    private final BudgetRepository budgetRepository;


    public MonthlyReportResponse generateMonthlyReport(LocalDate month){
        LocalDate startDate = month.withDayOfMonth(1);
        LocalDate endDate = startDate.plusMonths(1);

        BigDecimal totalIncome = transactionRepository.calculateTotalIncome(
                startDate, endDate
        );

        BigDecimal totalExpenses = transactionRepository.calculateTotalExpenses(
                startDate, endDate
        );

        BigDecimal balance = totalIncome.subtract(totalExpenses);

        List<Object[]> categoryExpenses =
                transactionRepository.findCategoryWiseExpenses(startDate, endDate);

        CategorySpendingSummary highestSpendingCategory = null;

        if (!categoryExpenses.isEmpty()) {
            Object[] highest = categoryExpenses.get(0);

            highestSpendingCategory = new CategorySpendingSummary();
            highestSpendingCategory.setCategoryId((Long) highest[0]);
            highestSpendingCategory.setCategoryName((String) highest[1]);
            highestSpendingCategory.setAmount((BigDecimal) highest[2]);
        }

        MonthlyBudgetSummary budgetSummary = null;

        Optional<Budget> overallBudget =
                budgetRepository.findByMonthAndCategoryIsNull(startDate);

        if (overallBudget.isPresent()) {
            Budget budget = overallBudget.get();

            budgetSummary = new MonthlyBudgetSummary();

            BigDecimal budgetLimit = budget.getAmount();
            BigDecimal remaining = budgetLimit.subtract(totalExpenses);

            BigDecimal percentageUsed = totalExpenses
                    .multiply(BigDecimal.valueOf(100))
                    .divide(budgetLimit, 2, RoundingMode.HALF_UP);

            budgetSummary.setLimit(budgetLimit);
            budgetSummary.setSpent(totalExpenses);
            budgetSummary.setRemaining(remaining);
            budgetSummary.setPercentageUsed(percentageUsed);
        }
        MonthlyReportResponse response = new MonthlyReportResponse();

        response.setMonth(startDate);
        response.setTotalIncome(totalIncome);
        response.setTotalExpenses(totalExpenses);
        response.setBalance(balance);
        response.setBudget(budgetSummary);
        response.setHighestSpendingCategory(highestSpendingCategory);

        return response;

    }
}
