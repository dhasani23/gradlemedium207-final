package com.gradlemedium207.common.dto;

/**
 * Generic API response wrapper that provides consistent response structure 
 * across all REST endpoints with success status, message, and data payload.
 * 
 * @param <T> The type of data payload this response contains
 */
public class ApiResponse<T> {
    
    /**
     * Boolean flag indicating if the operation was successful
     */
    private boolean success;
    
    /**
     * Human-readable message describing the operation result
     */
    private String message;
    
    /**
     * Generic data payload containing the actual response data
     */
    private T data;
    
    /**
     * Timestamp when the response was generated
     */
    private Long timestamp;

    /**
     * Default constructor
     */
    public ApiResponse() {
        this.timestamp = System.currentTimeMillis();
    }

    /**
     * Constructor with all fields
     * 
     * @param success whether the operation was successful
     * @param message descriptive message
     * @param data payload data
     */
    public ApiResponse(boolean success, String message, T data) {
        this.success = success;
        this.message = message;
        this.data = data;
        this.timestamp = System.currentTimeMillis();
    }

    /**
     * Creates a successful API response with data
     * 
     * @param data the payload data
     * @param <U> the type of data payload
     * @return a new ApiResponse instance
     */
    public static <U> ApiResponse<U> success(U data) {
        return new ApiResponse<>(true, "Operation successful", data);
    }

    /**
     * Creates a successful API response with data and message
     * 
     * @param data the payload data
     * @param message the custom success message
     * @param <U> the type of data payload
     * @return a new ApiResponse instance
     */
    public static <U> ApiResponse<U> success(U data, String message) {
        return new ApiResponse<>(true, message, data);
    }

    /**
     * Creates an error API response with message
     * 
     * @param message the error message
     * @param <U> the type of data payload
     * @return a new ApiResponse instance
     */
    public static <U> ApiResponse<U> error(String message) {
        return new ApiResponse<>(false, message, null);
    }

    /**
     * Returns whether the response indicates success
     * 
     * @return true if operation was successful, false otherwise
     */
    public boolean isSuccess() {
        return success;
    }

    /**
     * Sets the success flag
     * 
     * @param success the success status to set
     */
    public void setSuccess(boolean success) {
        this.success = success;
    }

    /**
     * Gets the response message
     * 
     * @return the message describing operation result
     */
    public String getMessage() {
        return message;
    }

    /**
     * Sets the response message
     * 
     * @param message the message to set
     */
    public void setMessage(String message) {
        this.message = message;
    }

    /**
     * Gets the response data
     * 
     * @return the data payload
     */
    public T getData() {
        return data;
    }

    /**
     * Sets the response data
     * 
     * @param data the data to set
     */
    public void setData(T data) {
        this.data = data;
    }

    /**
     * Gets the response timestamp
     * 
     * @return the timestamp when the response was generated
     */
    public Long getTimestamp() {
        return timestamp;
    }

    /**
     * Sets the response timestamp
     * 
     * @param timestamp the timestamp to set
     */
    public void setTimestamp(Long timestamp) {
        this.timestamp = timestamp;
    }

    /**
     * Returns a string representation of the API response
     * 
     * @return string representation
     */
    @Override
    public String toString() {
        return "ApiResponse{" +
                "success=" + success +
                ", message='" + message + '\'' +
                ", data=" + (data != null ? data : "null") +
                ", timestamp=" + timestamp +
                '}';
    }
    
    /**
     * Checks if two ApiResponse objects are equal
     * 
     * @param o the object to compare with
     * @return true if equal, false otherwise
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        ApiResponse<?> that = (ApiResponse<?>) o;

        if (success != that.success) return false;
        if (message != null ? !message.equals(that.message) : that.message != null) return false;
        if (data != null ? !data.equals(that.data) : that.data != null) return false;
        return timestamp != null ? timestamp.equals(that.timestamp) : that.timestamp == null;
    }

    /**
     * Generates a hash code for the ApiResponse object
     * 
     * @return the hash code
     */
    @Override
    public int hashCode() {
        int result = (success ? 1 : 0);
        result = 31 * result + (message != null ? message.hashCode() : 0);
        result = 31 * result + (data != null ? data.hashCode() : 0);
        result = 31 * result + (timestamp != null ? timestamp.hashCode() : 0);
        return result;
    }
}