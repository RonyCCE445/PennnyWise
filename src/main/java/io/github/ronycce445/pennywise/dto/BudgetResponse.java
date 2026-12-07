package io.github.ronycce445.pennywise.dto;

import io.github.ronycce445.pennywise.entity.Budget;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;


@Getter
@Setter
public class BudgetResponse {
    private Long id;
    private BigDecimal amount;
    private LocalDate month;
    private Long categoryId;
    private String categoryName;
    private BigDecimal spent;
    private BigDecimal remaining;
    private BigDecimal percentageUsed;

}
