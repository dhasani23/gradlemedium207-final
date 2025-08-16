package com.gradlemedium207.orderprocessing.config;

import org.springframework.stereotype.Component;

/**
 * Configuration properties class for Order Processing module.
 * 
 * This class encapsulates all configuration properties related to order processing,
 * allowing centralized management of settings for thread pools, retries, timeouts, etc.
 */
@Component
public class OrderProcessingProperties {
    
    /**
     * Core pool size for the task executor thread pool
     */
    private int corePoolSize = 10;
    
    /**
     * Maximum pool size for the task executor thread pool
     */
    private int maxPoolSize = 20;
    
    /**
     * Queue capacity for the task executor thread pool
     */
    private int queueCapacity = 100;
    
    /**
     * Thread keep-alive time in seconds
     */
    private int keepAliveSeconds = 60;
    
    /**
     * Prefix for thread names in the pool
     */
    private String threadNamePrefix = "order-processing-";
    
    /**
     * Maximum number of retries for failed operations
     */
    private int maxRetries = 3;
    
    /**
     * Timeout in seconds for inventory reservation
     */
    private int inventoryReserveTimeoutSeconds = 300;
    
    /**
     * Flag to enable/disable order notifications
     */
    private boolean notificationsEnabled = true;
    
    /**
     * Maximum number of items allowed in a single order
     */
    private int maxOrderItems = 50;
    
    /**
     * Maximum allowed cart value
     */
    private double maxCartValue = 10000.0;

    // Getters and setters

    public int getCorePoolSize() {
        return corePoolSize;
    }

    public void setCorePoolSize(int corePoolSize) {
        this.corePoolSize = corePoolSize;
    }

    public int getMaxPoolSize() {
        return maxPoolSize;
    }

    public void setMaxPoolSize(int maxPoolSize) {
        this.maxPoolSize = maxPoolSize;
    }

    public int getQueueCapacity() {
        return queueCapacity;
    }

    public void setQueueCapacity(int queueCapacity) {
        this.queueCapacity = queueCapacity;
    }

    public int getKeepAliveSeconds() {
        return keepAliveSeconds;
    }

    public void setKeepAliveSeconds(int keepAliveSeconds) {
        this.keepAliveSeconds = keepAliveSeconds;
    }

    public String getThreadNamePrefix() {
        return threadNamePrefix;
    }

    public void setThreadNamePrefix(String threadNamePrefix) {
        this.threadNamePrefix = threadNamePrefix;
    }

    public int getMaxRetries() {
        return maxRetries;
    }

    public void setMaxRetries(int maxRetries) {
        this.maxRetries = maxRetries;
    }

    public int getInventoryReserveTimeoutSeconds() {
        return inventoryReserveTimeoutSeconds;
    }

    public void setInventoryReserveTimeoutSeconds(int inventoryReserveTimeoutSeconds) {
        this.inventoryReserveTimeoutSeconds = inventoryReserveTimeoutSeconds;
    }

    public boolean isNotificationsEnabled() {
        return notificationsEnabled;
    }

    public void setNotificationsEnabled(boolean notificationsEnabled) {
        this.notificationsEnabled = notificationsEnabled;
    }

    public int getMaxOrderItems() {
        return maxOrderItems;
    }

    public void setMaxOrderItems(int maxOrderItems) {
        this.maxOrderItems = maxOrderItems;
    }

    public double getMaxCartValue() {
        return maxCartValue;
    }

    public void setMaxCartValue(double maxCartValue) {
        this.maxCartValue = maxCartValue;
    }
}