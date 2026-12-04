package io.github.ronycce445.pennywise.dto;

import io.github.ronycce445.pennywise.enums.TransactionType;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class TransactionResponse {

    private Long id;
    private String title;
    private BigDecimal amount;
    private TransactionType type;
    private LocalDate date;
    private String description;

    private Long categoryId;
    private String categoryName;
}