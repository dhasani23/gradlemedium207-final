package com.gradlemedium207.monitoring.dto;

import java.io.Serializable;

/**
 * Data Transfer Object (DTO) for memory usage information.
 * Contains details about heap and non-heap memory utilization.
 */
public class MemoryUsageDto implements Serializable {
    private static final long serialVersionUID = 1L;

    private long heapUsed;
    private long heapMax;
    private long heapCommitted;
    private double heapUtilizationPercent;
    
    private long nonHeapUsed;
    private long nonHeapMax;
    private long nonHeapCommitted;
    
    private long totalMemory;
    private long freeMemory;
    private long maxMemory;
    private double memoryUtilizationPercent;

    public MemoryUsageDto() {
        // Default constructor
    }

    /**
     * Calculate memory utilization percentages based on current values
     */
    public void calculateUtilization() {
        if (heapMax > 0) {
            this.heapUtilizationPercent = ((double) heapUsed / heapMax) * 100.0;
        }
        
        if (maxMemory > 0) {
            this.memoryUtilizationPercent = ((double) (maxMemory - freeMemory) / maxMemory) * 100.0;
        }
    }

    public long getHeapUsed() {
        return heapUsed;
    }

    public void setHeapUsed(long heapUsed) {
        this.heapUsed = heapUsed;
    }

    public long getHeapMax() {
        return heapMax;
    }

    public void setHeapMax(long heapMax) {
        this.heapMax = heapMax;
    }

    public long getHeapCommitted() {
        return heapCommitted;
    }

    public void setHeapCommitted(long heapCommitted) {
        this.heapCommitted = heapCommitted;
    }

    public double getHeapUtilizationPercent() {
        return heapUtilizationPercent;
    }

    public void setHeapUtilizationPercent(double heapUtilizationPercent) {
        this.heapUtilizationPercent = heapUtilizationPercent;
    }

    public long getNonHeapUsed() {
        return nonHeapUsed;
    }

    public void setNonHeapUsed(long nonHeapUsed) {
        this.nonHeapUsed = nonHeapUsed;
    }

    public long getNonHeapMax() {
        return nonHeapMax;
    }

    public void setNonHeapMax(long nonHeapMax) {
        this.nonHeapMax = nonHeapMax;
    }

    public long getNonHeapCommitted() {
        return nonHeapCommitted;
    }

    public void setNonHeapCommitted(long nonHeapCommitted) {
        this.nonHeapCommitted = nonHeapCommitted;
    }

    public long getTotalMemory() {
        return totalMemory;
    }

    public void setTotalMemory(long totalMemory) {
        this.totalMemory = totalMemory;
    }

    public long getFreeMemory() {
        return freeMemory;
    }

    public void setFreeMemory(long freeMemory) {
        this.freeMemory = freeMemory;
    }

    public long getMaxMemory() {
        return maxMemory;
    }

    public void setMaxMemory(long maxMemory) {
        this.maxMemory = maxMemory;
    }

    public double getMemoryUtilizationPercent() {
        return memoryUtilizationPercent;
    }

    public void setMemoryUtilizationPercent(double memoryUtilizationPercent) {
        this.memoryUtilizationPercent = memoryUtilizationPercent;
    }

    @Override
    public String toString() {
        return "MemoryUsageDto{" +
                "heapUsed=" + heapUsed +
                ", heapMax=" + heapMax +
                ", heapUtilizationPercent=" + heapUtilizationPercent +
                ", totalMemory=" + totalMemory +
                ", freeMemory=" + freeMemory +
                ", memoryUtilizationPercent=" + memoryUtilizationPercent +
                '}';
    }
}