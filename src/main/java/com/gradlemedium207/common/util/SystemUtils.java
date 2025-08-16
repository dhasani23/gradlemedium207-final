package com.gradlemedium207.common.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.File;
import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.OperatingSystemMXBean;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

/**
 * Utility class providing access to system information and diagnostics.
 * Used for monitoring system resources and application performance.
 */
@Component
public class SystemUtils {
    private static final Logger logger = LoggerFactory.getLogger(SystemUtils.class);
    
    private final OperatingSystemMXBean operatingSystemMXBean;
    private final MemoryMXBean memoryMXBean;
    
    public SystemUtils() {
        this.operatingSystemMXBean = ManagementFactory.getOperatingSystemMXBean();
        this.memoryMXBean = ManagementFactory.getMemoryMXBean();
    }
    
    /**
     * Get the current CPU load as a value between 0.0 and 1.0
     * 
     * @return CPU load as a double between 0.0 and 1.0, or -1.0 if not available
     */
    public double getCpuLoad() {
        double cpuLoad = operatingSystemMXBean.getSystemLoadAverage();
        
        // If system load is not available, try to get process CPU load using reflection
        if (cpuLoad < 0) {
            try {
                Method method = operatingSystemMXBean.getClass().getMethod("getProcessCpuLoad");
                method.setAccessible(true);
                cpuLoad = (double) method.invoke(operatingSystemMXBean);
            } catch (Exception e) {
                logger.warn("Failed to get CPU load using reflection", e);
                return -1.0;
            }
        }
        
        return cpuLoad;
    }
    
    /**
     * Get the current memory usage information
     * 
     * @return Map containing heap and non-heap memory info in bytes
     */
    public Map<String, Long> getMemoryInfo() {
        Map<String, Long> memoryInfo = new HashMap<>();
        
        // Get heap memory usage
        memoryInfo.put("heapUsed", memoryMXBean.getHeapMemoryUsage().getUsed());
        memoryInfo.put("heapMax", memoryMXBean.getHeapMemoryUsage().getMax());
        memoryInfo.put("heapCommitted", memoryMXBean.getHeapMemoryUsage().getCommitted());
        
        // Get non-heap memory usage
        memoryInfo.put("nonHeapUsed", memoryMXBean.getNonHeapMemoryUsage().getUsed());
        memoryInfo.put("nonHeapMax", memoryMXBean.getNonHeapMemoryUsage().getMax());
        memoryInfo.put("nonHeapCommitted", memoryMXBean.getNonHeapMemoryUsage().getCommitted());
        
        return memoryInfo;
    }
    
    /**
     * Get disk space information for the specified path
     * 
     * @param path The path to check disk space for
     * @return Map containing total, free and usable disk space in bytes
     */
    public Map<String, Long> getDiskSpaceInfo(String path) {
        Map<String, Long> diskInfo = new HashMap<>();
        
        try {
            File file = new File(path);
            diskInfo.put("total", file.getTotalSpace());
            diskInfo.put("free", file.getFreeSpace());
            diskInfo.put("usable", file.getUsableSpace());
        } catch (Exception e) {
            logger.error("Failed to get disk space information for path: " + path, e);
        }
        
        return diskInfo;
    }
    
    /**
     * Get information about the operating system
     * 
     * @return Map containing OS name, version, architecture and available processors
     */
    public Map<String, Object> getSystemInfo() {
        Map<String, Object> systemInfo = new HashMap<>();
        
        systemInfo.put("osName", System.getProperty("os.name"));
        systemInfo.put("osVersion", System.getProperty("os.version"));
        systemInfo.put("osArch", System.getProperty("os.arch"));
        systemInfo.put("availableProcessors", Runtime.getRuntime().availableProcessors());
        systemInfo.put("javaVersion", System.getProperty("java.version"));
        systemInfo.put("javaVendor", System.getProperty("java.vendor"));
        
        return systemInfo;
    }
    
    /**
     * Check if a specific application module is responsive and functioning
     * 
     * @param moduleName The name of the module to check
     * @return true if the module is healthy, false otherwise
     */
    public boolean isModuleHealthy(String moduleName) {
        // TODO: Implement actual health check logic for specific modules
        // This would typically involve checking connectivity, response times, etc.
        
        // For now, return a placeholder implementation
        return !("database".equals(moduleName) || "cache".equals(moduleName));
    }
}