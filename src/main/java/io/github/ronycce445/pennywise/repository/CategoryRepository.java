package io.github.ronycce445.pennywise.repository;

import io.github.ronycce445.pennywise.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Long> {
}