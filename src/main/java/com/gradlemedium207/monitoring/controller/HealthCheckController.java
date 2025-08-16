package com.gradlemedium207.monitoring.controller;

import com.gradlemedium207.monitoring.dto.DiskUsageDto;
import com.gradlemedium207.monitoring.dto.MemoryUsageDto;
import com.gradlemedium207.monitoring.dto.SystemHealthDto;
import com.gradlemedium207.monitoring.service.SystemMonitoringService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Health check controller that provides application health status, system metrics,
 * and readiness/liveness probes for monitoring and deployment orchestration.
 */
@RestController
@RequestMapping("/api/health")
public class HealthCheckController {
    private static final Logger logger = LoggerFactory.getLogger(HealthCheckController.class);
    
    private final SystemMonitoringService systemMonitoringService;
    
    /**
     * Constructor with dependency injection
     * 
     * @param systemMonitoringService System monitoring service for health checks
     */
    @Autowired
    public HealthCheckController(SystemMonitoringService systemMonitoringService) {
        this.systemMonitoringService = systemMonitoringService;
    }
    
    /**
     * Returns overall application health status.
     * This endpoint provides comprehensive health information about the application.
     * 
     * @return ResponseEntity containing health status and detailed metrics
     */
    @GetMapping("")
    public ResponseEntity<Map<String, Object>> health() {
        logger.debug("Health check requested");
        
        try {
            SystemHealthDto healthDto = systemMonitoringService.getSystemHealth();
            Map<String, Object> response = new HashMap<>();
            
            response.put("status", healthDto.getStatus());
            response.put("timestamp", System.currentTimeMillis());
            response.put("memoryMetrics", healthDto.getMemoryMetrics());
            response.put("cpuUsage", healthDto.getCpuUsage());
            response.put("diskMetrics", healthDto.getDiskMetrics());
            response.put("jvmMetrics", healthDto.getJvmMetrics());
            response.put("moduleHealth", healthDto.getModuleHealth());
            
            // Determine HTTP status based on health
            HttpStatus httpStatus = "UP".equals(healthDto.getStatus()) 
                ? HttpStatus.OK 
                : "DEGRADED".equals(healthDto.getStatus())
                    ? HttpStatus.OK
                    : HttpStatus.SERVICE_UNAVAILABLE;
            
            return new ResponseEntity<>(response, httpStatus);
        } catch (Exception e) {
            logger.error("Error while processing health check request", e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("status", "ERROR");
            errorResponse.put("timestamp", System.currentTimeMillis());
            errorResponse.put("message", "Error processing health check: " + e.getMessage());
            
            return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Returns application readiness status.
     * This endpoint is intended for use by Kubernetes or other orchestration systems
     * to determine if the application is ready to receive traffic.
     * 
     * @return ResponseEntity containing readiness status
     */
    @GetMapping("/readiness")
    public ResponseEntity<Map<String, Object>> readiness() {
        logger.debug("Readiness check requested");
        
        try {
            SystemHealthDto healthDto = systemMonitoringService.getSystemHealth();
            Map<String, Object> response = new HashMap<>();
            
            // For readiness, we care about critical modules and system status
            Map<String, Boolean> criticalModules = healthDto.getModuleHealth().entrySet().stream()
                .filter(entry -> isCriticalModule(entry.getKey()))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
            
            boolean allCriticalModulesUp = criticalModules.values().stream().allMatch(status -> status);
            String status = allCriticalModulesUp ? "READY" : "NOT_READY";
            
            response.put("status", status);
            response.put("timestamp", System.currentTimeMillis());
            response.put("modules", criticalModules);
            
            HttpStatus httpStatus = "READY".equals(status) 
                ? HttpStatus.OK 
                : HttpStatus.SERVICE_UNAVAILABLE;
            
            return new ResponseEntity<>(response, httpStatus);
        } catch (Exception e) {
            logger.error("Error while processing readiness check", e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("status", "ERROR");
            errorResponse.put("timestamp", System.currentTimeMillis());
            
            return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Returns application liveness status.
     * This endpoint is intended for use by Kubernetes or other orchestration systems
     * to determine if the application is alive and functioning.
     * 
     * @return ResponseEntity containing liveness status
     */
    @GetMapping("/liveness")
    public ResponseEntity<Map<String, Object>> liveness() {
        logger.debug("Liveness check requested");
        
        try {
            // For liveness, we just need to know if the application is responsive
            // and if core system functions are working
            Map<String, Object> response = new HashMap<>();
            
            // Simple check - if we can process the request, the app is alive
            response.put("status", "ALIVE");
            response.put("timestamp", System.currentTimeMillis());
            
            // Add a basic memory check to ensure the JVM is not in a bad state
            MemoryUsageDto memoryUsage = systemMonitoringService.getMemoryUsage();
            boolean memoryOk = memoryUsage.getHeapUtilizationPercent() < 95.0; // Critical memory threshold
            
            if (!memoryOk) {
                response.put("status", "CRITICAL");
                response.put("memoryUtilization", memoryUsage.getHeapUtilizationPercent());
                return new ResponseEntity<>(response, HttpStatus.SERVICE_UNAVAILABLE);
            }
            
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            logger.error("Error while processing liveness check", e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("status", "ERROR");
            errorResponse.put("timestamp", System.currentTimeMillis());
            
            // If we get an exception during liveness check, return 500 to indicate problem
            return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Returns system metrics.
     * This endpoint provides detailed system metrics for monitoring.
     * 
     * @return ResponseEntity containing system metrics
     */
    @GetMapping("/metrics")
    public ResponseEntity<Map<String, Object>> metrics() {
        logger.debug("Metrics check requested");
        
        try {
            Map<String, Object> metrics = new HashMap<>();
            metrics.put("timestamp", System.currentTimeMillis());
            
            // Get memory metrics
            MemoryUsageDto memoryUsage = systemMonitoringService.getMemoryUsage();
            Map<String, Object> memoryMetrics = new HashMap<>();
            memoryMetrics.put("heapUsed", memoryUsage.getHeapUsed());
            memoryMetrics.put("heapMax", memoryUsage.getHeapMax());
            memoryMetrics.put("heapUtilizationPercent", memoryUsage.getHeapUtilizationPercent());
            memoryMetrics.put("nonHeapUsed", memoryUsage.getNonHeapUsed());
            memoryMetrics.put("totalMemory", memoryUsage.getTotalMemory());
            memoryMetrics.put("freeMemory", memoryUsage.getFreeMemory());
            metrics.put("memory", memoryMetrics);
            
            // Get CPU metrics
            double cpuUsage = systemMonitoringService.getCpuUsage();
            Map<String, Object> cpuMetrics = new HashMap<>();
            cpuMetrics.put("usagePercent", cpuUsage);
            cpuMetrics.put("availableProcessors", Runtime.getRuntime().availableProcessors());
            metrics.put("cpu", cpuMetrics);
            
            // Get disk metrics
            DiskUsageDto diskUsage = systemMonitoringService.getDiskUsage();
            Map<String, Object> diskMetrics = new HashMap<>();
            diskMetrics.put("totalSpace", diskUsage.getTotalSpace());
            diskMetrics.put("freeSpace", diskUsage.getFreeSpace());
            diskMetrics.put("usagePercent", diskUsage.getUsagePercent());
            diskMetrics.put("volumes", diskUsage.getVolumeInfo());
            metrics.put("disk", diskMetrics);
            
            // Add module health
            metrics.put("modules", systemMonitoringService.checkModuleHealth());
            
            return new ResponseEntity<>(metrics, HttpStatus.OK);
        } catch (Exception e) {
            logger.error("Error while collecting metrics", e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("status", "ERROR");
            errorResponse.put("timestamp", System.currentTimeMillis());
            errorResponse.put("message", "Error collecting metrics: " + e.getMessage());
            
            return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Returns application information.
     * This endpoint provides general information about the application.
     * 
     * @return ResponseEntity containing application information
     */
    @GetMapping("/info")
    public ResponseEntity<Map<String, String>> info() {
        logger.debug("Application info requested");
        
        try {
            Map<String, String> info = new HashMap<>();
            
            // Add application information
            info.put("name", "gradlemedium207");
            info.put("description", "A comprehensive e-commerce platform built with Spring Boot");
            info.put("version", getApplicationVersion());
            info.put("buildTime", getBuildTime());
            info.put("environment", getEnvironment());
            info.put("javaVersion", System.getProperty("java.version"));
            info.put("javaVendor", System.getProperty("java.vendor"));
            info.put("osName", System.getProperty("os.name"));
            info.put("osVersion", System.getProperty("os.version"));
            
            return new ResponseEntity<>(info, HttpStatus.OK);
        } catch (Exception e) {
            logger.error("Error while collecting application info", e);
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("status", "ERROR");
            errorResponse.put("message", "Error collecting application info: " + e.getMessage());
            
            return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Helper method to determine if a module is critical for application readiness
     * 
     * @param moduleName Name of the module to check
     * @return True if the module is critical, false otherwise
     */
    private boolean isCriticalModule(String moduleName) {
        // Define which modules are critical for the application to be considered ready
        return "database".equals(moduleName) || 
               "security".equals(moduleName) || 
               "cache".equals(moduleName) || 
               "userManagement".equals(moduleName);
    }
    
    /**
     * Helper method to get the application version.
     * 
     * @return Application version string
     */
    private String getApplicationVersion() {
        // FIXME: Implement proper version retrieval from application properties
        return "1.0.0"; 
    }
    
    /**
     * Helper method to get the build time.
     * 
     * @return Build time string
     */
    private String getBuildTime() {
        // FIXME: Implement proper build time retrieval from application manifest
        return "2023-05-15T12:00:00Z";
    }
    
    /**
     * Helper method to get the current environment.
     * 
     * @return Environment name
     */
    private String getEnvironment() {
        // TODO: Get environment from Spring profiles
        return System.getProperty("spring.profiles.active", "development");
    }
}