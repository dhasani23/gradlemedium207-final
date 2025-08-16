package com.gradlemedium207.common.exception;

/**
 * Base exception class that provides common exception functionality and error code handling
 * for all custom exceptions in the system. This class extends RuntimeException and adds
 * additional fields for tracking error codes and user-friendly messages.
 * 
 * All custom application exceptions should extend this class to maintain consistent
 * error handling and reporting throughout the application.
 */
public class BaseException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * Error code identifying the specific type of exception.
     * This can be used for client-side error handling and internationalization.
     */
    private String errorCode;
    
    /**
     * User-friendly error message that can be displayed to end users.
     * This message should not contain technical details or sensitive information.
     */
    private String userMessage;

    /**
     * Constructs a new BaseException with the specified detail message.
     *
     * @param message the detail message (which is saved for later retrieval by the {@link #getMessage()} method)
     */
    public BaseException(String message) {
        super(message);
    }

    /**
     * Constructs a new BaseException with the specified detail message and error code.
     *
     * @param message   the detail message
     * @param errorCode the error code identifying the exception type
     */
    public BaseException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
        // FIXME: Consider setting a default user message based on the error code
    }

    /**
     * Constructs a new BaseException with the specified detail message and cause.
     *
     * @param message the detail message
     * @param cause   the cause of the exception
     */
    public BaseException(String message, Throwable cause) {
        super(message, cause);
        // TODO: Extract error code from cause if it's another BaseException
    }
    
    /**
     * Gets the error code associated with this exception.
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
    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }

    /**
     * Gets the user-friendly error message.
     *
     * @return the user message, may be null if not set
     */
    public String getUserMessage() {
        return userMessage;
    }

    /**
     * Sets the user-friendly error message.
     *
     * @param userMessage the user message to set
     */
    public void setUserMessage(String userMessage) {
        this.userMessage = userMessage;
    }
}