package io.github.ronycce445.pennywise.exception;

public class CategoryTypeChangeException extends RuntimeException {

    public CategoryTypeChangeException(Long id) {
        super("Cannot change the type of category with ID " + id
                + " because it is being used by transactions");
    }
}