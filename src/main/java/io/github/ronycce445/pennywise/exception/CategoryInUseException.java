package io.github.ronycce445.pennywise.exception;

public class CategoryInUseException extends RuntimeException {

    public CategoryInUseException(Long id) {
        super("Cannot delete category with ID " + id
                + " because it is being used by transactions");
    }
}