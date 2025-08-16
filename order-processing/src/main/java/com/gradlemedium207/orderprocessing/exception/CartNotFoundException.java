package com.gradlemedium207.orderprocessing.exception;

/**
 * Exception thrown when a requested shopping cart cannot be found.
 */
public class CartNotFoundException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * Constructs a new cart not found exception with the specified detail message.
     *
     * @param message the detail message
     */
    public CartNotFoundException(String message) {
        super(message);
    }

    /**
     * Constructs a new cart not found exception with the specified detail message and cause.
     *
     * @param message the detail message
     * @param cause the cause
     */
    public CartNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}