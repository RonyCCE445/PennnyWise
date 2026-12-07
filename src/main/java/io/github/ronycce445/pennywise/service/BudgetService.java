package io.github.ronycce445.pennywise.service;


import io.github.ronycce445.pennywise.dto.BudgetRequest;
import io.github.ronycce445.pennywise.dto.BudgetResponse;
import io.github.ronycce445.pennywise.entity.Budget;
import io.github.ronycce445.pennywise.exception.BudgetNotFoundException;
import io.github.ronycce445.pennywise.repository.BudgetRepository;
import io.github.ronycce445.pennywise.repository.CategoryRepository;
import io.github.ronycce445.pennywise.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import io.github.ronycce445.pennywise.entity.Category;
import io.github.ronycce445.pennywise.enums.TransactionType;
import io.github.ronycce445.pennywise.exception.CategoryNotFoundException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class BudgetService {

    private final BudgetRepository budgetRepository;
    private final CategoryRepository categoryRepository;
    private final TransactionRepository transactionRepository;

    public BudgetService(
            BudgetRepository budgetRepository,
            CategoryRepository categoryRepository,
            TransactionRepository transactionRepository) {

        this.budgetRepository = budgetRepository;
        this.categoryRepository = categoryRepository;
        this.transactionRepository = transactionRepository;
    }

    public BudgetResponse createBudget(BudgetRequest request) {

        Budget budget = new Budget();

        budget.setAmount(request.getAmount());
        budget.setMonth(request.getMonth());

        if (request.getCategoryId() != null) {
            Category category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() ->
                            new CategoryNotFoundException(request.getCategoryId())
                    );

            if (category.getType() != TransactionType.EXPENSE) {
                throw new IllegalArgumentException(
                        "Budgets can only be assigned to EXPENSE categories"
                );
            }

            budget.setCategory(category);
        }

        budget.setMonth(budget.getMonth().withDayOfMonth(1));

        boolean budgetExists;

        if (budget.getCategory() == null) {
            budgetExists = budgetRepository
                    .existsByMonthAndCategoryIsNull(budget.getMonth());
        } else {
            budgetExists = budgetRepository
                    .existsByMonthAndCategoryId(
                            budget.getMonth(),
                            budget.getCategory().getId()
                    );
        }

        if (budgetExists) {
            throw new IllegalArgumentException(
                    "A budget already exists for this month and category"
            );
        }

        Budget savedBudget = budgetRepository.save(budget);

        return mapToResponse(savedBudget);
    }


    public BudgetResponse updateBudget(Long id, BudgetRequest request) {
        Budget budget = budgetRepository.findById(id)
                .orElseThrow(() -> new BudgetNotFoundException(id));

        LocalDate normalizedMonth = request.getMonth()
                .withDayOfMonth(1);

        Category category = null;

        if (request.getCategoryId() != null) {
            category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() ->
                            new CategoryNotFoundException(request.getCategoryId()));

            if (category.getType() != TransactionType.EXPENSE) {
                throw new IllegalArgumentException(
                        "Budgets can only be assigned to EXPENSE categories"
                );
            }
        }

        boolean duplicate;

        if (category == null) {
            duplicate = budgetRepository.existsByMonthAndCategoryIsNullAndIdNot(
                    normalizedMonth, id
            );
        } else {
            duplicate = budgetRepository.existsByMonthAndCategoryIdAndIdNot(
                    normalizedMonth, category.getId(), id
            );
        }

        if (duplicate) {
            throw new IllegalArgumentException(
                    "A budget already exists for this month and category"
            );
        }

        budget.setAmount(request.getAmount());
        budget.setMonth(normalizedMonth);
        budget.setCategory(category);

        Budget updatedBudget = budgetRepository.save(budget);

        return mapToResponse(updatedBudget);
    }

    private BigDecimal calculateSpent(Budget budget) {
        LocalDate startDate = budget.getMonth();

        LocalDate endDate = startDate.plusMonths(1);

        if (budget.getCategory() != null) {

            return transactionRepository.calculateCategoryExpenses(
                    budget.getCategory().getId(),
                    startDate,
                    endDate
            );

        } else {

            return transactionRepository.calculateTotalExpenses(
                    startDate,
                    endDate
            );
        }

        }

    private BudgetResponse mapToResponse(Budget budget) {

        BudgetResponse response = new BudgetResponse();

        response.setId(budget.getId());
        response.setAmount(budget.getAmount());
        response.setMonth(budget.getMonth());

        if (budget.getCategory() != null) {
            response.setCategoryId(budget.getCategory().getId());
            response.setCategoryName(budget.getCategory().getName());
        }

        BigDecimal spent = calculateSpent(budget);

        BigDecimal remaining = budget.getAmount().subtract(spent);

        response.setSpent(spent);
        response.setRemaining(remaining);

        BigDecimal percentageUsed = spent
                .multiply(BigDecimal.valueOf(100))
                .divide(budget.getAmount(), 2, RoundingMode.HALF_UP);

        response.setPercentageUsed(percentageUsed);

        return response;

        }
    public List<BudgetResponse> getBudgetsByMonth(LocalDate month) {

        LocalDate normalizedMonth = month.withDayOfMonth(1);

        List<Budget> budgets = budgetRepository.findAllByMonth(normalizedMonth);

        return budgets.stream()
                .map(this::mapToResponse)
                .toList();
    }
    public BudgetResponse getBudgetById(Long id) {

        Budget budget = budgetRepository.findById(id)
                .orElseThrow(() ->
                        new BudgetNotFoundException(id)
                );

        return mapToResponse(budget);
    }

    public void deleteBudget(Long id) {
        Budget budget = budgetRepository.findById(id)
                .orElseThrow(() -> new BudgetNotFoundException(id));

        budgetRepository.delete(budget);
    }


}


