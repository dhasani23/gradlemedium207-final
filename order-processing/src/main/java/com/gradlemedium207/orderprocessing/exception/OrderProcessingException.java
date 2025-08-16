package com.gradlemedium207.orderprocessing.exception;

/**
 * Base exception class for order processing operations.
 * 
 * This exception serves as the parent class for all exceptions related to 
 * order processing in the system. It provides a standardized way to handle
 * error codes and detailed error messages across the order processing module.
 * 
 * @author gradlemedium207
 * @version 1.0
 */
public class OrderProcessingException extends RuntimeException {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * Error code associated with the exception
     */
    private String errorCode;
    
    /**
     * Detailed error message
     */
    private String errorMessage;
    
    /**
     * Constructs a new OrderProcessingException with the specified detail message.
     * 
     * @param message the detail message
     */
    public OrderProcessingException(String message) {
        super(message);
        this.errorMessage = message;
    }
    
    /**
     * Constructs a new OrderProcessingException with the specified detail message and cause.
     * 
     * @param message the detail message
     * @param cause the cause of the exception
     */
    public OrderProcessingException(String message, Throwable cause) {
        super(message, cause);
        this.errorMessage = message;
    }
    
    /**
     * Constructs a new OrderProcessingException with the specified error code and message.
     * 
     * @param errorCode the error code associated with this exception
     * @param message the detail message
     */
    public OrderProcessingException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
        this.errorMessage = message;
    }
    
    /**
     * Returns the error code associated with this exception.
     * 
     * @return the error code, may be null if not set
     */
    public String getErrorCode() {
        return errorCode;
    }
    
    /**
     * Sets the error code for this exception.
     * 
     * @param errorCode the error code to set
     */
    protected void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }
    
    /**
     * Returns the detailed error message.
     * 
     * @return the error message
     */
    public String getErrorMessage() {
        return errorMessage;
    }
}