package io.github.ronycce445.pennywise.repository;
import io.github.ronycce445.pennywise.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.time.LocalDate;

public interface TransactionRepository
        extends JpaRepository<Transaction, Long> {

    boolean existsByCategoryId(Long categoryId);

    @Query("""
        SELECT COALESCE(SUM(t.amount), 0)
        FROM Transaction t
        WHERE t.type = 'EXPENSE'
        AND t.date >= :startDate
        AND t.date < :endDate
        """)
    BigDecimal calculateTotalExpenses(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    @Query("""
        SELECT COALESCE(SUM(t.amount), 0)
        FROM Transaction t
        WHERE t.type = 'EXPENSE'
        AND t.category.id = :categoryId
        AND t.date >= :startDate
        AND t.date < :endDate
        """)
    BigDecimal calculateCategoryExpenses(
            @Param("categoryId") Long categoryId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );
}