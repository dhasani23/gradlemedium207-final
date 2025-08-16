package com.gradlemedium207.common.integration;

import java.util.Map;

/**
 * Interface for handling communication between different modules in the application.
 * Provides methods to send requests to and receive responses from various modules.
 * 
 * @author gradlemedium207
 */
public interface ModuleCommunicator {
    
    /**
     * Sends a request to a specific module and returns the response.
     *
     * @param targetModule the name of the target module
     * @param requestType the type of request being made
     * @param payload the data payload to send
     * @param <T> the expected return type
     * @return the response from the target module
     */
    <T> T sendRequest(String targetModule, String requestType, Object payload);
    
    /**
     * Checks if a module is available for communication.
     *
     * @param moduleName the name of the module to check
     * @return true if the module is available, false otherwise
     */
    boolean isModuleAvailable(String moduleName);
    
    /**
     * Retrieves the current status of all modules in the system.
     *
     * @return a map of module names to their current status
     */
    Map<String, String> getAllModuleStatuses();
    
    /**
     * Registers a callback handler for responses from a specific module.
     *
     * @param sourceModule the module to receive responses from
     * @param handler the callback handler to process responses
     */
    void registerResponseHandler(String sourceModule, ModuleResponseHandler handler);
    
    /**
     * Initializes the communication channels with a specific module.
     *
     * @param moduleName the name of the module to initialize communication with
     * @return true if initialization was successful, false otherwise
     */
    boolean initializeModuleCommunication(String moduleName);
}