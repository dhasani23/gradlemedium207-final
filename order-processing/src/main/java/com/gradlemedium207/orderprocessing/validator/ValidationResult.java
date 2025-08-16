package com.gradlemedium207.orderprocessing.validator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents the result of a validation operation.
 * This class encapsulates validation status and error messages.
 */
public class ValidationResult {
    private boolean valid;
    private List<String> errors;

    /**
     * Default constructor - creates a valid result with no errors.
     */
    public ValidationResult() {
        this.valid = true;
        this.errors = new ArrayList<>();
    }

    /**
     * Constructor with validation status and error messages.
     * 
     * @param valid whether the validation passed
     * @param errors list of error messages
     */
    public ValidationResult(boolean valid, List<String> errors) {
        this.valid = valid;
        this.errors = errors != null ? new ArrayList<>(errors) : new ArrayList<>();
    }

    /**
     * Creates a valid validation result.
     * 
     * @return a validation result with valid=true and no errors
     */
    public static ValidationResult valid() {
        return new ValidationResult();
    }

    /**
     * Creates an invalid validation result with the given error message.
     * 
     * @param errorMessage the error message
     * @return a validation result with valid=false and the specified error
     */
    public static ValidationResult invalid(String errorMessage) {
        List<String> errors = new ArrayList<>();
        errors.add(errorMessage);
        return new ValidationResult(false, errors);
    }

    /**
     * Creates an invalid validation result with the given error messages.
     * 
     * @param errors the list of error messages
     * @return a validation result with valid=false and the specified errors
     */
    public static ValidationResult invalid(List<String> errors) {
        return new ValidationResult(false, errors);
    }

    /**
     * Adds an error to the validation result and sets valid to false.
     * 
     * @param errorMessage the error message to add
     */
    public void addError(String errorMessage) {
        if (errorMessage != null && !errorMessage.trim().isEmpty()) {
            this.errors.add(errorMessage);
            this.valid = false;
        }
    }

    /**
     * Adds all errors from another validation result to this one.
     * If the other result has errors, this result will be marked as invalid.
     * 
     * @param otherResult the other validation result to merge with
     */
    public void merge(ValidationResult otherResult) {
        if (otherResult != null && !otherResult.isValid()) {
            this.errors.addAll(otherResult.getErrors());
            this.valid = false;
        }
    }

    /**
     * @return true if validation passed, false otherwise
     */
    public boolean isValid() {
        return valid;
    }

    /**
     * @param valid set the validation status
     */
    public void setValid(boolean valid) {
        this.valid = valid;
    }

    /**
     * @return an unmodifiable list of error messages
     */
    public List<String> getErrors() {
        return Collections.unmodifiableList(errors);
    }

    /**
     * @return a concatenated string of all error messages, separated by newlines
     */
    public String getErrorMessages() {
        if (errors.isEmpty()) {
            return "";
        }
        return String.join("\n", errors);
    }

    @Override
    public String toString() {
        return "ValidationResult{" +
                "valid=" + valid +
                ", errors=" + errors +
                '}';
    }
}