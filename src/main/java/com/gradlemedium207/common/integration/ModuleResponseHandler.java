package com.gradlemedium207.common.integration;

/**
 * Interface for handling responses from other modules in the application.
 * Implements the callback pattern for asynchronous module communication.
 * 
 * @author gradlemedium207
 */
public interface ModuleResponseHandler {
    
    /**
     * Handles a response received from another module.
     *
     * @param sourceModule the module that sent the response
     * @param responseType the type of response received
     * @param payload the data payload in the response
     */
    void handleResponse(String sourceModule, String responseType, Object payload);
    
    /**
     * Handles errors that occur during module communication.
     *
     * @param sourceModule the module where the error occurred
     * @param errorCode the error code
     * @param errorMessage the error message
     */
    void handleError(String sourceModule, String errorCode, String errorMessage);
}