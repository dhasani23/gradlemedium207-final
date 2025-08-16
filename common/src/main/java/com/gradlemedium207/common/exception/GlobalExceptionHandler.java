package com.gradlemedium207.common.exception;

import com.gradlemedium207.common.dto.ErrorResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.context.request.WebRequest;

import javax.validation.ConstraintViolation;
import javax.validation.ConstraintViolationException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Global exception handler for the application.
 */
@ControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * Handle validation exceptions (custom validation errors).
     */
    @ExceptionHandler(ValidationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<ErrorResponse> handleValidationException(ValidationException ex, WebRequest request) {
        logger.error("Validation error: {}", ex.getMessage());
        
        ErrorResponse errorResponse = new ErrorResponse(
            String.valueOf(HttpStatus.BAD_REQUEST.value()),
            "Validation Error",
            request.getDescription(false)
        );
        
        // Add validation errors
        errorResponse.addValidationErrors(ex.getFieldErrors());
        errorResponse.setTimestamp(System.currentTimeMillis());
        
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }
    
    /**
     * Handle business exceptions (custom business logic errors).
     */
    @ExceptionHandler(BusinessException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<ErrorResponse> handleBusinessException(BusinessException ex, WebRequest request) {
        logger.error("Business logic error: {}", ex.getMessage());
        
        ErrorResponse errorResponse = new ErrorResponse(
            String.valueOf(HttpStatus.BAD_REQUEST.value()),
            "Business Rule Violation",
            request.getDescription(false)
        );
        
        errorResponse.setTimestamp(System.currentTimeMillis());
        
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }
    
    /**
     * Handle resource not found exceptions.
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ResponseEntity<ErrorResponse> handleResourceNotFoundException(ResourceNotFoundException ex, WebRequest request) {
        logger.error("Resource not found: {}", ex.getMessage());
        
        ErrorResponse errorResponse = new ErrorResponse(
            String.valueOf(HttpStatus.NOT_FOUND.value()),
            "Resource Not Found",
            request.getDescription(false)
        );
        
        errorResponse.setTimestamp(System.currentTimeMillis());
        
        return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
    }
    
    /**
     * Handle method argument validation failures from @Valid annotations.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<ErrorResponse> handleMethodArgumentNotValid(MethodArgumentNotValidException ex, WebRequest request) {
        logger.error("Validation error in method arguments: {}", ex.getMessage());
        
        ErrorResponse errorResponse = new ErrorResponse(
            String.valueOf(HttpStatus.BAD_REQUEST.value()),
            "Validation Error",
            request.getDescription(false)
        );
        
        // Extract field errors
        Map<String, String> fieldErrors = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error -> 
            fieldErrors.put(error.getField(), error.getDefaultMessage())
        );
        
        errorResponse.addValidationErrors(fieldErrors);
        errorResponse.setTimestamp(System.currentTimeMillis());
        
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }
    
    /**
     * Handle constraint violation exceptions from @Validated annotations on method parameters.
     */
    @ExceptionHandler(ConstraintViolationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<ErrorResponse> handleConstraintViolation(ConstraintViolationException ex, WebRequest request) {
        logger.error("Constraint violation: {}", ex.getMessage());
        
        ErrorResponse errorResponse = new ErrorResponse(
            String.valueOf(HttpStatus.BAD_REQUEST.value()),
            "Validation Error",
            request.getDescription(false)
        );
        
        // Extract constraint violations
        Map<String, String> fieldErrors = new HashMap<>();
        ex.getConstraintViolations().forEach(violation -> 
            fieldErrors.put(violation.getPropertyPath().toString(), violation.getMessage())
        );
        
        errorResponse.addValidationErrors(fieldErrors);
        errorResponse.setTimestamp(System.currentTimeMillis());
        
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }
    
    /**
     * Handle all other unhandled exceptions.
     */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception ex, WebRequest request) {
        logger.error("Unhandled exception: ", ex);
        
        ErrorResponse errorResponse = new ErrorResponse(
            String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()),
            "Internal Server Error",
            request.getDescription(false)
        );
        
        errorResponse.setTimestamp(System.currentTimeMillis());
        errorResponse.setMessage("An unexpected error occurred. Please contact support.");
        
        return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}