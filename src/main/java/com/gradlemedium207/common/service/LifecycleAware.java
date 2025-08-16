package com.gradlemedium207.common.service;

/**
 * Interface for services that need to be aware of application lifecycle events.
 * Implementing services will receive notifications during startup and shutdown phases
 * and can perform initialization and cleanup operations.
 */
public interface LifecycleAware {
    
    /**
     * Called during application startup to initialize the service.
     * Implementations should perform any necessary setup tasks here.
     */
    void onStartup();
    
    /**
     * Called during application shutdown to allow cleanup operations.
     * Implementations should perform resource cleanup, connection closing, etc.
     */
    void onShutdown();
    
    /**
     * Returns the name of the service for logging and management purposes.
     * 
     * @return The service name
     */
    String getServiceName();
    
    /**
     * Returns the priority order in which this service should be initialized or shut down.
     * Lower values indicate higher priority (will be initialized earlier and shut down later).
     * 
     * @return The initialization priority
     */
    default int getOrder() {
        return 100; // Default medium priority
    }
}