package io.github.ronycce445.pennywise.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;


@Getter
@Setter
public class CategorySpendingSummary {
    private Long categoryId;
    private String categoryName;
    private BigDecimal amount;
}
