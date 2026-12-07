package io.github.ronycce445.pennywise.repository;

import io.github.ronycce445.pennywise.entity.Budget;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface BudgetRepository extends JpaRepository<Budget, Long> {
    boolean existsByMonthAndCategoryId(LocalDate month, Long categoryId);

    boolean existsByMonthAndCategoryIsNull(LocalDate month);
    List<Budget> findAllByMonth(LocalDate month);

    boolean existsByMonthAndCategoryIdAndIdNot(
            LocalDate month, Long categoryId, Long id
    );

    boolean existsByMonthAndCategoryIsNullAndIdNot(
            LocalDate month, Long id
    );

}
