package com.gradlemedium207.monitoring.service;

import com.gradlemedium207.common.util.SystemUtils;
import com.gradlemedium207.monitoring.dto.DiskUsageDto;
import com.gradlemedium207.monitoring.dto.MemoryUsageDto;
import com.gradlemedium207.monitoring.dto.SystemHealthDto;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Tag;
import io.micrometer.core.instrument.Tags;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.io.File;
import java.lang.management.ManagementFactory;
import java.lang.management.RuntimeMXBean;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service that monitors system health, performance metrics, and provides
 * diagnostic information about application modules and their dependencies.
 */
@Service
public class SystemMonitoringService {
    private static final Logger logger = LoggerFactory.getLogger(SystemMonitoringService.class);
    
    // List of important application modules to monitor
    private static final List<String> APPLICATION_MODULES = Arrays.asList(
            "database", "cache", "security", "messaging", "productCatalog",
            "orderProcessing", "userManagement", "paymentGateway");
    
    private final MeterRegistry meterRegistry;
    private final SystemUtils systemUtils;
    
    /**
     * Constructs a new SystemMonitoringService with dependencies
     * 
     * @param meterRegistry The meter registry for metrics collection
     * @param systemUtils System utility for system information
     */
    @Autowired
    public SystemMonitoringService(MeterRegistry meterRegistry, SystemUtils systemUtils) {
        this.meterRegistry = meterRegistry;
        this.systemUtils = systemUtils;
    }
    
    /**
     * Initialize metrics and gauges after construction
     */
    @PostConstruct
    public void init() {
        logger.info("Initializing system monitoring service and registering metrics");
        registerMetricsGauges();
    }
    
    /**
     * Register metrics gauges for system monitoring
     */
    private void registerMetricsGauges() {
        // Register CPU usage gauge
        Gauge.builder("system.cpu.usage", this, service -> service.getCpuUsage())
             .description("Recent CPU usage")
             .register(meterRegistry);
        
        // Register memory usage gauges
        Gauge.builder("system.memory.used", this, service -> {
                MemoryUsageDto memoryUsage = service.getMemoryUsage();
                return memoryUsage.getHeapUsed();
             })
             .description("Used heap memory")
             .baseUnit("bytes")
             .register(meterRegistry);
        
        Gauge.builder("system.memory.max", this, service -> {
                MemoryUsageDto memoryUsage = service.getMemoryUsage();
                return memoryUsage.getHeapMax();
             })
             .description("Maximum heap memory")
             .baseUnit("bytes")
             .register(meterRegistry);
        
        // Register disk usage gauge for application directory
        Gauge.builder("system.disk.usage", this, service -> {
                DiskUsageDto diskUsage = service.getDiskUsage();
                return diskUsage.getUsagePercent();
             })
             .description("Disk usage percentage")
             .baseUnit("percent")
             .register(meterRegistry);
             
        // Register module health gauges
        Map<String, Boolean> moduleHealth = this.checkModuleHealth();
        moduleHealth.forEach((moduleName, health) -> {
            Gauge.builder("system.module.health", moduleHealth, map -> map.get(moduleName) ? 1.0 : 0.0)
                 .description("Module health status (1=healthy, 0=unhealthy)")
                 .tag("module", moduleName)
                 .register(meterRegistry);
        });
    }
    
    /**
     * Gets comprehensive system health information including memory, CPU,
     * disk usage, and module health status.
     * 
     * @return SystemHealthDto containing all health information
     */
    public SystemHealthDto getSystemHealth() {
        logger.debug("Collecting comprehensive system health information");
        
        SystemHealthDto healthDto = new SystemHealthDto();
        
        try {
            // Get memory information
            MemoryUsageDto memoryUsage = getMemoryUsage();
            Map<String, Object> memoryMetrics = new HashMap<>();
            memoryMetrics.put("heapUsed", memoryUsage.getHeapUsed());
            memoryMetrics.put("heapMax", memoryUsage.getHeapMax());
            memoryMetrics.put("heapUtilizationPercent", memoryUsage.getHeapUtilizationPercent());
            memoryMetrics.put("totalMemory", memoryUsage.getTotalMemory());
            memoryMetrics.put("freeMemory", memoryUsage.getFreeMemory());
            memoryMetrics.put("freePercentage", 100 - memoryUsage.getMemoryUtilizationPercent());
            healthDto.setMemoryMetrics(memoryMetrics);
            
            // Get CPU usage
            double cpuUsage = getCpuUsage();
            healthDto.setCpuUsage(cpuUsage);
            
            // Get disk usage information
            DiskUsageDto diskUsage = getDiskUsage();
            Map<String, Object> diskMetrics = new HashMap<>();
            diskMetrics.put("totalSpace", diskUsage.getTotalSpace());
            diskMetrics.put("freeSpace", diskUsage.getFreeSpace());
            diskMetrics.put("usagePercent", diskUsage.getUsagePercent());
            diskMetrics.put("volumeInfo", diskUsage.getVolumeInfo());
            healthDto.setDiskMetrics(diskMetrics);
            
            // Get system information
            healthDto.setSystemInfo(systemUtils.getSystemInfo());
            
            // Get JVM metrics
            RuntimeMXBean runtimeMXBean = ManagementFactory.getRuntimeMXBean();
            Map<String, Object> jvmMetrics = new HashMap<>();
            jvmMetrics.put("uptime", runtimeMXBean.getUptime());
            jvmMetrics.put("startTime", runtimeMXBean.getStartTime());
            jvmMetrics.put("vmName", runtimeMXBean.getVmName());
            jvmMetrics.put("vmVendor", runtimeMXBean.getVmVendor());
            jvmMetrics.put("vmVersion", runtimeMXBean.getVmVersion());
            healthDto.setJvmMetrics(jvmMetrics);
            
            // Get module health
            healthDto.setModuleHealth(checkModuleHealth());
            
            // Calculate overall status
            healthDto.setStatus(healthDto.calculateOverallStatus());
        } catch (Exception e) {
            logger.error("Error collecting system health information", e);
            healthDto.setStatus("ERROR");
        }
        
        return healthDto;
    }
    
    /**
     * Gets current memory usage statistics including heap and non-heap memory.
     * 
     * @return MemoryUsageDto with memory usage details
     */
    public MemoryUsageDto getMemoryUsage() {
        logger.debug("Collecting memory usage information");
        
        MemoryUsageDto memoryUsageDto = new MemoryUsageDto();
        
        try {
            // Get memory info from SystemUtils
            Map<String, Long> memoryInfo = systemUtils.getMemoryInfo();
            
            // Set heap memory values
            memoryUsageDto.setHeapUsed(memoryInfo.get("heapUsed"));
            memoryUsageDto.setHeapMax(memoryInfo.get("heapMax"));
            memoryUsageDto.setHeapCommitted(memoryInfo.get("heapCommitted"));
            
            // Set non-heap memory values
            memoryUsageDto.setNonHeapUsed(memoryInfo.get("nonHeapUsed"));
            memoryUsageDto.setNonHeapMax(memoryInfo.get("nonHeapMax"));
            memoryUsageDto.setNonHeapCommitted(memoryInfo.get("nonHeapCommitted"));
            
            // Set runtime memory information
            Runtime runtime = Runtime.getRuntime();
            memoryUsageDto.setTotalMemory(runtime.totalMemory());
            memoryUsageDto.setFreeMemory(runtime.freeMemory());
            memoryUsageDto.setMaxMemory(runtime.maxMemory());
            
            // Calculate utilization percentages
            memoryUsageDto.calculateUtilization();
        } catch (Exception e) {
            logger.error("Error collecting memory usage information", e);
        }
        
        return memoryUsageDto;
    }
    
    /**
     * Gets current CPU usage percentage.
     * 
     * @return Double representing CPU usage percentage (0-100)
     */
    public double getCpuUsage() {
        logger.debug("Collecting CPU usage information");
        
        try {
            // Get CPU load from SystemUtils
            double cpuLoad = systemUtils.getCpuLoad();
            
            // Convert from 0-1 scale to percentage (0-100)
            if (cpuLoad >= 0) {
                // If we have a valid reading, multiply by 100 for percentage
                // For systems with multiple cores, this could exceed 100%
                double availableProcessors = Runtime.getRuntime().availableProcessors();
                return (cpuLoad / availableProcessors) * 100.0;
            } else {
                // If system load is not available, return -1
                logger.warn("CPU load information is not available");
                return -1.0;
            }
        } catch (Exception e) {
            logger.error("Error collecting CPU usage information", e);
            return -1.0;
        }
    }
    
    /**
     * Gets disk usage information for the application directory.
     * 
     * @return DiskUsageDto with disk usage details
     */
    public DiskUsageDto getDiskUsage() {
        logger.debug("Collecting disk usage information");
        
        DiskUsageDto diskUsageDto = new DiskUsageDto();
        
        try {
            // Get disk space info for application directory
            String appPath = System.getProperty("user.dir");
            Map<String, Long> diskInfo = systemUtils.getDiskSpaceInfo(appPath);
            
            diskUsageDto.setTotalSpace(diskInfo.get("total"));
            diskUsageDto.setFreeSpace(diskInfo.get("free"));
            diskUsageDto.setUsableSpace(diskInfo.get("usable"));
            
            // Calculate usage percentage
            diskUsageDto.calculateUsagePercent();
            
            // Add volume info
            diskUsageDto.addVolumeInfo(appPath, 
                                      diskInfo.get("total"), 
                                      diskInfo.get("free"), 
                                      diskInfo.get("usable"));
            
            // FIXME: Add support for monitoring multiple disk volumes
            // Currently only monitoring the application directory volume
            
            // Check for common mount points on Unix-like systems
            if (!System.getProperty("os.name").toLowerCase().contains("win")) {
                addVolumeIfExists(diskUsageDto, "/");
                addVolumeIfExists(diskUsageDto, "/home");
                addVolumeIfExists(diskUsageDto, "/var");
                addVolumeIfExists(diskUsageDto, "/tmp");
            }
        } catch (Exception e) {
            logger.error("Error collecting disk usage information", e);
        }
        
        return diskUsageDto;
    }
    
    /**
     * Helper method to add volume information if the path exists
     * 
     * @param diskUsageDto The DTO to add volume info to
     * @param path The path to check and add
     */
    private void addVolumeIfExists(DiskUsageDto diskUsageDto, String path) {
        File file = new File(path);
        if (file.exists()) {
            Map<String, Long> diskInfo = systemUtils.getDiskSpaceInfo(path);
            diskUsageDto.addVolumeInfo(path, 
                                      diskInfo.get("total"), 
                                      diskInfo.get("free"), 
                                      diskInfo.get("usable"));
        }
    }
    
    /**
     * Checks health status of all application modules.
     * 
     * @return Map of module names to boolean health status (true = healthy)
     */
    public Map<String, Boolean> checkModuleHealth() {
        logger.debug("Checking health of all application modules");
        
        Map<String, Boolean> moduleHealth = new HashMap<>();
        
        // Check health status of each module using SystemUtils
        for (String moduleName : APPLICATION_MODULES) {
            boolean isHealthy = systemUtils.isModuleHealthy(moduleName);
            moduleHealth.put(moduleName, isHealthy);
            
            if (!isHealthy) {
                logger.warn("Module {} is reporting unhealthy status", moduleName);
            }
        }
        
        return moduleHealth;
    }
    
    /**
     * Scheduled task to periodically log system health information
     * Runs every 15 minutes by default
     */
    @Scheduled(fixedRateString = "${monitoring.health.check.rate:900000}")
    public void logSystemHealth() {
        SystemHealthDto healthDto = getSystemHealth();
        
        if (!"UP".equals(healthDto.getStatus())) {
            logger.warn("System health status: {} - Memory usage: {}%, CPU usage: {}%",
                    healthDto.getStatus(),
                    healthDto.getMemoryMetrics().get("heapUtilizationPercent"),
                    healthDto.getCpuUsage());
            
            // Log unhealthy modules
            healthDto.getModuleHealth().entrySet().stream()
                .filter(entry -> !entry.getValue())
                .forEach(entry -> logger.warn("Module {} is unhealthy", entry.getKey()));
        } else {
            logger.info("System health status: {} - Memory usage: {}%, CPU usage: {}%",
                    healthDto.getStatus(),
                    healthDto.getMemoryMetrics().get("heapUtilizationPercent"),
                    healthDto.getCpuUsage());
        }
    }
    
    /**
     * TODO: Implement custom metric collection for specific application needs
     * This would allow capturing application-specific metrics beyond standard system metrics
     */
}