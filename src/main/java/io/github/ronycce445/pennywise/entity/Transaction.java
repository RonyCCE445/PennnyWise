package io.github.ronycce445.pennywise.entity;

import java.math.BigDecimal;
import java.time.LocalDate;

import io.github.ronycce445.pennywise.enums.TransactionType;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.persistence.*;

import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "transactions")
public class Transaction {

    public Transaction() {}

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Getter
    private Long id;

    @Setter
    @Getter
    @NotBlank
    @Column(nullable = false)
    private String title;

    @Getter
    @Setter
    @NotNull
    @DecimalMin(value = "0.01", message = "Amount must be greater than zero")
    @Column(precision = 19, scale = 2, nullable = false)
    private BigDecimal amount;

    @Getter
    @Setter
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionType type;

    @Getter
    @Setter
    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "category_id")
    private Category category;

    @Getter
    @Setter
    @NotNull
    @Column(nullable = false)
    private LocalDate date;

    @Getter
    @Setter
    private String description;

}