package com.gradlemedium207.monitoring.dto;

import java.util.Map;
import java.util.HashMap;
import java.io.Serializable;

/**
 * Data Transfer Object (DTO) for system health information.
 * Contains comprehensive system health data including memory, CPU, disk, and JVM information.
 */
public class SystemHealthDto implements Serializable {
    private static final long serialVersionUID = 1L;

    private String status;
    private Map<String, Object> systemInfo;
    private Map<String, Object> memoryMetrics;
    private Double cpuUsage;
    private Map<String, Object> diskMetrics;
    private Map<String, Object> jvmMetrics;
    private Map<String, Boolean> moduleHealth;

    public SystemHealthDto() {
        this.systemInfo = new HashMap<>();
        this.memoryMetrics = new HashMap<>();
        this.diskMetrics = new HashMap<>();
        this.jvmMetrics = new HashMap<>();
        this.moduleHealth = new HashMap<>();
    }

    /**
     * Calculate the overall system health status based on metrics and module health
     * 
     * @return A string representing the overall health status ("UP", "DOWN", or "DEGRADED")
     */
    public String calculateOverallStatus() {
        // Check if any modules are down
        boolean anyModuleDown = moduleHealth.values().stream().anyMatch(health -> !health);
        
        // Check if CPU usage is too high (over 80%)
        boolean cpuCritical = cpuUsage != null && cpuUsage > 0.8;
        
        // Check if memory usage is too high
        boolean memoryLow = false;
        if (memoryMetrics.containsKey("freePercentage")) {
            Double freePercentage = (Double) memoryMetrics.get("freePercentage");
            memoryLow = freePercentage < 15.0;
        }
        
        // Calculate status
        if (anyModuleDown || cpuCritical || memoryLow) {
            return moduleHealth.values().stream().allMatch(health -> !health) ? "DOWN" : "DEGRADED";
        }
        
        return "UP";
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Map<String, Object> getSystemInfo() {
        return systemInfo;
    }

    public void setSystemInfo(Map<String, Object> systemInfo) {
        this.systemInfo = systemInfo;
    }

    public Map<String, Object> getMemoryMetrics() {
        return memoryMetrics;
    }

    public void setMemoryMetrics(Map<String, Object> memoryMetrics) {
        this.memoryMetrics = memoryMetrics;
    }

    public Double getCpuUsage() {
        return cpuUsage;
    }

    public void setCpuUsage(Double cpuUsage) {
        this.cpuUsage = cpuUsage;
    }

    public Map<String, Object> getDiskMetrics() {
        return diskMetrics;
    }

    public void setDiskMetrics(Map<String, Object> diskMetrics) {
        this.diskMetrics = diskMetrics;
    }

    public Map<String, Object> getJvmMetrics() {
        return jvmMetrics;
    }

    public void setJvmMetrics(Map<String, Object> jvmMetrics) {
        this.jvmMetrics = jvmMetrics;
    }

    public Map<String, Boolean> getModuleHealth() {
        return moduleHealth;
    }

    public void setModuleHealth(Map<String, Boolean> moduleHealth) {
        this.moduleHealth = moduleHealth;
    }
    
    @Override
    public String toString() {
        return "SystemHealthDto{" +
                "status='" + status + '\'' +
                ", cpuUsage=" + cpuUsage +
                ", moduleHealth=" + moduleHealth +
                '}';
    }
}