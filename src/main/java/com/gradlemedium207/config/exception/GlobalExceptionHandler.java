package com.gradlemedium207.config.exception;

import com.gradlemedium207.common.dto.ErrorResponse;
import com.gradlemedium207.common.exception.BusinessException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.context.request.WebRequest;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

/**
 * Global exception handler that provides centralized exception handling across the entire application,
 * converting exceptions to appropriate HTTP responses.
 * 
 * This class handles exceptions thrown from any controller in the application and translates them
 * into standardized error responses with appropriate HTTP status codes.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Logger for exception handling
     */
    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * Handles business exceptions and returns appropriate error response.
     * 
     * @param ex the business exception
     * @param request the current request
     * @return a response entity with error details
     */
    @ExceptionHandler(BusinessException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<ErrorResponse> handleBusinessException(BusinessException ex, HttpServletRequest request) {
        logger.error("Business exception occurred: {}", ex.getMessage(), ex);
        
        ErrorResponse errorResponse = createErrorResponse(
            ex.getMessage(),
            ex.getErrorCode() != null ? ex.getErrorCode() : "BUSINESS_ERROR"
        );
        errorResponse.setPath(request.getRequestURI());
        
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    /**
     * Handles validation exceptions from request body validation.
     * 
     * @param ex the validation exception
     * @param request the current request
     * @return a response entity with validation error details
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<ErrorResponse> handleValidationException(
            MethodArgumentNotValidException ex,
            HttpServletRequest request) {
        
        logger.error("Validation exception occurred: {}", ex.getMessage());
        
        Map<String, String> validationErrors = new HashMap<>();
        
        // Extract field-specific validation errors
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            validationErrors.put(fieldError.getField(), fieldError.getDefaultMessage());
        }
        
        ErrorResponse errorResponse = createErrorResponse(
            "Validation failed. Please check the input data.",
            "VALIDATION_ERROR"
        );
        errorResponse.setPath(request.getRequestURI());
        errorResponse.setValidationErrors(validationErrors);
        
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    /**
     * Handles all other unhandled exceptions.
     * 
     * @param ex the exception
     * @param request the current request
     * @return a response entity with generic error details
     */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception ex, HttpServletRequest request) {
        // Log the full stack trace for internal errors
        logger.error("Unhandled exception occurred", ex);
        
        // For security reasons, don't expose detailed error information to client
        ErrorResponse errorResponse = createErrorResponse(
            "An unexpected error occurred. Please contact support.",
            "INTERNAL_SERVER_ERROR"
        );
        errorResponse.setPath(request.getRequestURI());
        
        // FIXME: Add monitoring/alerting for unhandled exceptions
        
        return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    /**
     * Creates a standardized error response.
     * 
     * @param message error message
     * @param code error code
     * @return the error response object
     */
    private ErrorResponse createErrorResponse(String message, String code) {
        ErrorResponse errorResponse = new ErrorResponse();
        errorResponse.setMessage(message);
        errorResponse.setErrorCode(code);
        errorResponse.setTimestamp(System.currentTimeMillis());
        
        // TODO: Add correlation ID for error tracking across services
        
        return errorResponse;
    }
}