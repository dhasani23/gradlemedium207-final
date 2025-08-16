package com.gradlemedium207.integration.service;

import com.gradlemedium207.common.integration.ModuleCommunicator;
import com.gradlemedium207.common.event.EventPublisher;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Service that handles integration between different modules, manages cross-module 
 * communication, and ensures data consistency across module boundaries.
 * 
 * This service acts as a central point for module initialization, data synchronization,
 * cross-module event publishing, and validation of data consistency between modules.
 * 
 * @author gradlemedium207
 */
@Service
public class SystemIntegrationService {

    private static final Logger logger = LoggerFactory.getLogger(SystemIntegrationService.class);
    
    private final ModuleCommunicator moduleCommunicator;
    private final EventPublisher eventPublisher;
    
    // Map to track module initialization status
    private final Map<String, Boolean> moduleInitStatus = new ConcurrentHashMap<>();
    
    // List of registered module names
    private final List<String> registeredModules = new ArrayList<>();
    
    /**
     * Constructor with required dependencies.
     *
     * @param moduleCommunicator the module communication handler
     * @param eventPublisher the event publisher for cross-module events
     */
    @Autowired
    public SystemIntegrationService(ModuleCommunicator moduleCommunicator, EventPublisher eventPublisher) {
        this.moduleCommunicator = moduleCommunicator;
        this.eventPublisher = eventPublisher;
        
        // Register core modules
        registeredModules.add("user-management");
        registeredModules.add("product-catalog");
        registeredModules.add("order-processing");
        registeredModules.add("payment-gateway");
    }
    
    /**
     * Initializes all application modules in the correct order.
     * Ensures that module dependencies are respected during initialization.
     */
    public void initializeModules() {
        logger.info("Starting application module initialization...");
        
        try {
            // First initialize common module as it's a dependency for all others
            boolean commonSuccess = moduleCommunicator.initializeModuleCommunication("common");
            moduleInitStatus.put("common", commonSuccess);
            
            if (!commonSuccess) {
                logger.error("Failed to initialize common module. Aborting further initialization.");
                return;
            }
            
            // Initialize other modules in dependency order
            for (String moduleName : registeredModules) {
                logger.info("Initializing module: {}", moduleName);
                boolean success = moduleCommunicator.initializeModuleCommunication(moduleName);
                moduleInitStatus.put(moduleName, success);
                
                if (!success) {
                    logger.warn("Module initialization failed for: {}", moduleName);
                } else {
                    logger.info("Successfully initialized module: {}", moduleName);
                }
                
                // Small delay between module initializations to prevent resource contention
                try {
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    logger.warn("Module initialization interrupted", e);
                }
            }
            
            logger.info("Module initialization completed. Success rate: {}%", 
                    calculateInitializationSuccessRate());
            
        } catch (Exception e) {
            logger.error("Unexpected error during module initialization", e);
            throw new RuntimeException("Failed to initialize application modules", e);
        }
    }
    
    /**
     * Synchronizes data between source and target modules to ensure consistency.
     * 
     * @param sourceModule the source module name
     * @param targetModule the target module name
     */
    public void synchronizeData(String sourceModule, String targetModule) {
        logger.info("Starting data synchronization from {} to {}", sourceModule, targetModule);
        
        // Validate that both modules are available
        if (!isModuleAvailable(sourceModule) || !isModuleAvailable(targetModule)) {
            logger.error("Cannot synchronize data. One or both modules are unavailable: {} -> {}", 
                    sourceModule, targetModule);
            return;
        }
        
        try {
            // Get data from source module
            Map<String, Object> sourceData = new HashMap<>();
            sourceData.put("operation", "SYNC_REQUEST");
            sourceData.put("targetModule", targetModule);
            
            // Request data from source module
            @SuppressWarnings("unchecked")
            Map<String, Object> dataToSync = moduleCommunicator.sendRequest(
                    sourceModule, "GET_SYNC_DATA", sourceData);
            
            if (dataToSync == null || dataToSync.isEmpty()) {
                logger.warn("No data available to synchronize from {} to {}", sourceModule, targetModule);
                return;
            }
            
            // Send data to target module
            Map<String, Object> syncRequest = new HashMap<>();
            syncRequest.put("operation", "APPLY_SYNC_DATA");
            syncRequest.put("sourceModule", sourceModule);
            syncRequest.put("data", dataToSync);
            
            // Process synchronization on target module
            Object syncResult = moduleCommunicator.sendRequest(
                    targetModule, "APPLY_SYNC_DATA", syncRequest);
            
            // Log result
            logger.info("Data synchronization completed from {} to {}. Result: {}", 
                    sourceModule, targetModule, syncResult);
            
        } catch (Exception e) {
            logger.error("Error during data synchronization between {} and {}", 
                    sourceModule, targetModule, e);
            // FIXME: Add retry mechanism for failed synchronization attempts
        }
    }
    
    /**
     * Publishes events to target modules to ensure cross-module communication.
     * 
     * @param event the event to publish
     * @param targetModules list of target modules to receive the event
     */
    public void publishCrossModuleEvent(Object event, List<String> targetModules) {
        if (event == null) {
            logger.warn("Cannot publish null event");
            return;
        }
        
        if (targetModules == null || targetModules.isEmpty()) {
            logger.info("No target modules specified, publishing to all modules");
            eventPublisher.publishEvent(event);
            return;
        }
        
        // Validate target modules
        List<String> availableTargets = new ArrayList<>();
        for (String module : targetModules) {
            if (isModuleAvailable(module)) {
                availableTargets.add(module);
            } else {
                logger.warn("Skipping unavailable module for event publishing: {}", module);
            }
        }
        
        if (availableTargets.isEmpty()) {
            logger.warn("No available target modules to publish event of type: {}", 
                    event.getClass().getSimpleName());
            return;
        }
        
        // Publish event to specified modules
        boolean success = eventPublisher.publishEventToModules(event, availableTargets);
        
        if (success) {
            logger.info("Successfully published event of type {} to {} modules", 
                    event.getClass().getSimpleName(), availableTargets.size());
        } else {
            logger.error("Failed to publish event of type {} to target modules", 
                    event.getClass().getSimpleName());
            // TODO: Implement event publishing retry mechanism
        }
    }
    
    /**
     * Validates data consistency across all modules.
     * 
     * @return true if all modules have consistent data, false otherwise
     */
    public boolean validateModuleConsistency() {
        logger.info("Starting validation of module data consistency");
        
        Map<String, Object> validationResults = new HashMap<>();
        boolean allConsistent = true;
        
        for (String moduleName : registeredModules) {
            if (!isModuleAvailable(moduleName)) {
                logger.warn("Module {} is not available for consistency validation", moduleName);
                allConsistent = false;
                continue;
            }
            
            try {
                // Request validation from each module
                Object result = moduleCommunicator.sendRequest(
                        moduleName, "VALIDATE_CONSISTENCY", null);
                
                if (result instanceof Map) {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> moduleValidation = (Map<String, Object>) result;
                    Boolean isConsistent = (Boolean) moduleValidation.get("consistent");
                    
                    if (isConsistent != null && !isConsistent) {
                        allConsistent = false;
                    }
                    
                    validationResults.put(moduleName, moduleValidation);
                }
            } catch (Exception e) {
                logger.error("Error validating consistency for module: {}", moduleName, e);
                allConsistent = false;
            }
        }
        
        // Cross-module validation
        for (String sourceModule : registeredModules) {
            for (String targetModule : registeredModules) {
                if (!sourceModule.equals(targetModule)) {
                    boolean crossModuleConsistent = validateCrossModuleConsistency(sourceModule, targetModule);
                    if (!crossModuleConsistent) {
                        allConsistent = false;
                    }
                }
            }
        }
        
        logger.info("Module consistency validation completed. All consistent: {}", allConsistent);
        if (!allConsistent) {
            logger.info("Validation results: {}", validationResults);
        }
        
        return allConsistent;
    }
    
    /**
     * Helper method to validate consistency between two modules.
     * 
     * @param sourceModule the source module name
     * @param targetModule the target module name
     * @return true if the modules have consistent data, false otherwise
     */
    private boolean validateCrossModuleConsistency(String sourceModule, String targetModule) {
        if (!isModuleAvailable(sourceModule) || !isModuleAvailable(targetModule)) {
            return false;
        }
        
        try {
            Map<String, Object> request = new HashMap<>();
            request.put("targetModule", targetModule);
            
            Object result = moduleCommunicator.sendRequest(
                    sourceModule, "CROSS_MODULE_VALIDATION", request);
            
            if (result instanceof Boolean) {
                return (Boolean) result;
            }
            
            return false;
        } catch (Exception e) {
            logger.error("Error validating cross-module consistency between {} and {}", 
                    sourceModule, targetModule, e);
            return false;
        }
    }
    
    /**
     * Helper method to check if a module is available.
     * 
     * @param moduleName the name of the module to check
     * @return true if the module is available, false otherwise
     */
    private boolean isModuleAvailable(String moduleName) {
        // Check if module has been initialized
        Boolean initialized = moduleInitStatus.get(moduleName);
        if (initialized == null || !initialized) {
            return false;
        }
        
        // Check if module is currently available
        return moduleCommunicator.isModuleAvailable(moduleName);
    }
    
    /**
     * Calculates the success rate of module initialization.
     * 
     * @return the percentage of successfully initialized modules
     */
    private double calculateInitializationSuccessRate() {
        int totalModules = moduleInitStatus.size();
        if (totalModules == 0) {
            return 0;
        }
        
        long successCount = moduleInitStatus.values().stream()
                .filter(Boolean::booleanValue)
                .count();
        
        return (successCount * 100.0) / totalModules;
    }
}