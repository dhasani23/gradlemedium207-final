package com.gradlemedium207.common.dto;

/**
 * Generic response DTO for API operations.
 * Provides a standardized structure for all API responses.
 * 
 * @param <T> The type of data payload contained in the response
 */
public class ResponseDto<T> {
    
    /**
     * Status code of the response
     */
    private int statusCode;
    
    /**
     * Status message or description
     */
    private String message;
    
    /**
     * Data payload of the response
     */
    private T data;
    
    /**
     * Error details if applicable
     */
    private String error;
    
    /**
     * Timestamp of the response
     */
    private long timestamp;

    /**
     * Default constructor
     */
    public ResponseDto() {
        this.timestamp = System.currentTimeMillis();
    }

    /**
     * Constructor with data payload
     * 
     * @param statusCode HTTP status code
     * @param message Status message
     * @param data Response data
     */
    public ResponseDto(int statusCode, String message, T data) {
        this();
        this.statusCode = statusCode;
        this.message = message;
        this.data = data;
    }

    /**
     * Constructor for error responses
     * 
     * @param statusCode HTTP status code
     * @param message Status message
     * @param error Error details
     */
    public ResponseDto(int statusCode, String message, String error) {
        this();
        this.statusCode = statusCode;
        this.message = message;
        this.error = error;
    }

    /**
     * Create a successful response
     * 
     * @param data The data payload
     * @param <U> Type of the data payload
     * @return A new ResponseDto instance
     */
    public static <U> ResponseDto<U> success(U data) {
        return new ResponseDto<>(200, "Success", data);
    }

    /**
     * Create a successful response with custom status code
     * 
     * @param statusCode HTTP status code
     * @param message Status message
     * @param data The data payload
     * @param <U> Type of the data payload
     * @return A new ResponseDto instance
     */
    public static <U> ResponseDto<U> success(int statusCode, String message, U data) {
        return new ResponseDto<>(statusCode, message, data);
    }

    /**
     * Create an error response
     * 
     * @param statusCode HTTP status code
     * @param message Error message
     * @param error Error details
     * @param <U> Type of the data payload
     * @return A new ResponseDto instance
     */
    public static <U> ResponseDto<U> error(int statusCode, String message, String error) {
        ResponseDto<U> response = new ResponseDto<>();
        response.setStatusCode(statusCode);
        response.setMessage(message);
        response.setError(error);
        return response;
    }

    /**
     * Get status code
     * 
     * @return The status code
     */
    public int getStatusCode() {
        return statusCode;
    }

    /**
     * Set status code
     * 
     * @param statusCode The status code to set
     */
    public void setStatusCode(int statusCode) {
        this.statusCode = statusCode;
    }

    /**
     * Get status message
     * 
     * @return The status message
     */
    public String getMessage() {
        return message;
    }

    /**
     * Set status message
     * 
     * @param message The status message to set
     */
    public void setMessage(String message) {
        this.message = message;
    }

    /**
     * Get data payload
     * 
     * @return The data payload
     */
    public T getData() {
        return data;
    }

    /**
     * Set data payload
     * 
     * @param data The data payload to set
     */
    public void setData(T data) {
        this.data = data;
    }

    /**
     * Get error details
     * 
     * @return The error details
     */
    public String getError() {
        return error;
    }

    /**
     * Set error details
     * 
     * @param error The error details to set
     */
    public void setError(String error) {
        this.error = error;
    }

    /**
     * Get response timestamp
     * 
     * @return The timestamp
     */
    public long getTimestamp() {
        return timestamp;
    }

    /**
     * Set response timestamp
     * 
     * @param timestamp The timestamp to set
     */
    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    /**
     * Check if the response indicates success
     * 
     * @return true if status code is between 200 and 299, false otherwise
     */
    public boolean isSuccess() {
        return statusCode >= 200 && statusCode < 300;
    }

    @Override
    public String toString() {
        return "ResponseDto{" +
                "statusCode=" + statusCode +
                ", message='" + message + '\'' +
                ", data=" + data +
                ", error='" + error + '\'' +
                ", timestamp=" + timestamp +
                '}';
    }
}