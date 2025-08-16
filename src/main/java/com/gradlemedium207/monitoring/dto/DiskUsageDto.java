package com.gradlemedium207.monitoring.dto;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

/**
 * Data Transfer Object (DTO) for disk usage information.
 * Provides details about total, free, and used disk space.
 */
public class DiskUsageDto implements Serializable {
    private static final long serialVersionUID = 1L;

    private long totalSpace;
    private long freeSpace;
    private long usableSpace;
    private double usagePercent;
    private Map<String, Map<String, Long>> volumeInfo;

    public DiskUsageDto() {
        this.volumeInfo = new HashMap<>();
    }
    
    /**
     * Calculate disk usage percentage based on total and free space
     */
    public void calculateUsagePercent() {
        if (totalSpace > 0) {
            this.usagePercent = ((double) (totalSpace - freeSpace) / totalSpace) * 100.0;
        }
    }

    /**
     * Add information about a specific volume/disk
     * 
     * @param volumePath The path to the volume
     * @param total Total disk space in bytes
     * @param free Free disk space in bytes
     * @param usable Usable disk space in bytes
     */
    public void addVolumeInfo(String volumePath, long total, long free, long usable) {
        Map<String, Long> diskInfo = new HashMap<>();
        diskInfo.put("total", total);
        diskInfo.put("free", free);
        diskInfo.put("usable", usable);
        diskInfo.put("used", total - free);
        
        this.volumeInfo.put(volumePath, diskInfo);
    }
    
    /**
     * Check if any disk partition is critically low on space
     * 
     * @param thresholdPercent The threshold percentage (e.g., 10 for 10%)
     * @return true if any disk has less than the threshold percentage free space
     */
    public boolean isAnyDiskCritical(double thresholdPercent) {
        for (Map<String, Long> diskInfo : volumeInfo.values()) {
            long total = diskInfo.get("total");
            long free = diskInfo.get("free");
            
            if (total > 0) {
                double freePercent = ((double) free / total) * 100.0;
                if (freePercent < thresholdPercent) {
                    return true;
                }
            }
        }
        
        return false;
    }

    public long getTotalSpace() {
        return totalSpace;
    }

    public void setTotalSpace(long totalSpace) {
        this.totalSpace = totalSpace;
    }

    public long getFreeSpace() {
        return freeSpace;
    }

    public void setFreeSpace(long freeSpace) {
        this.freeSpace = freeSpace;
    }

    public long getUsableSpace() {
        return usableSpace;
    }

    public void setUsableSpace(long usableSpace) {
        this.usableSpace = usableSpace;
    }

    public double getUsagePercent() {
        return usagePercent;
    }

    public void setUsagePercent(double usagePercent) {
        this.usagePercent = usagePercent;
    }

    public Map<String, Map<String, Long>> getVolumeInfo() {
        return volumeInfo;
    }

    public void setVolumeInfo(Map<String, Map<String, Long>> volumeInfo) {
        this.volumeInfo = volumeInfo;
    }
    
    @Override
    public String toString() {
        return "DiskUsageDto{" +
                "totalSpace=" + totalSpace +
                ", freeSpace=" + freeSpace +
                ", usagePercent=" + usagePercent +
                ", volumes=" + volumeInfo.size() +
                '}';
    }
}