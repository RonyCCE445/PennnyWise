package io.github.ronycce445.pennywise.exception;

public class CategoryTypeMismatchException extends RuntimeException {

    public CategoryTypeMismatchException() {
        super("Category type must match transaction type");
    }
}