package io.github.ronycce445.pennywise.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;


@Getter
@Setter
public class MonthlyReportResponse {

    private LocalDate month;
    private BigDecimal totalIncome;
    private BigDecimal totalExpenses;
    private BigDecimal balance;
    private MonthlyBudgetSummary budget;
    private CategorySpendingSummary highestSpendingCategory;

}
