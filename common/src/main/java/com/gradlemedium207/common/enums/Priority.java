package com.gradlemedium207.common.enums;

/**
 * Enumeration for priority levels used across the application for task prioritization and processing.
 * This enum provides a standardized way to represent different priority levels for various
 * business operations, tasks, and processes.
 * 
 * <p>The priority levels can be used to determine the order of processing for tasks,
 * the urgency of operations, and the allocation of resources based on importance.</p>
 * 
 * @since 1.0
 */
public enum Priority {
    /**
     * High priority level for urgent tasks or critical operations.
     * Tasks with HIGH priority should be processed first and receive immediate attention.
     */
    HIGH,
    
    /**
     * Medium priority level for normal business operations.
     * Tasks with MEDIUM priority represent standard business processes that should be
     * handled in a timely manner but aren't critical or urgent.
     */
    MEDIUM,
    
    /**
     * Low priority level for non-critical or background tasks.
     * Tasks with LOW priority can be processed when resources are available and
     * after higher priority tasks have been handled.
     */
    LOW;
    
    /**
     * Returns a string representation of the priority level.
     *
     * @return a string representation of this priority
     */
    @Override
    public String toString() {
        // Capitalize first letter only
        return name().charAt(0) + name().substring(1).toLowerCase();
    }
    
    /**
     * Utility method to check if the priority is high.
     * 
     * @return true if this priority is HIGH, false otherwise
     */
    public boolean isHigh() {
        return this == HIGH;
    }
    
    /**
     * Utility method to check if the priority is medium.
     * 
     * @return true if this priority is MEDIUM, false otherwise
     */
    public boolean isMedium() {
        return this == MEDIUM;
    }
    
    /**
     * Utility method to check if the priority is low.
     * 
     * @return true if this priority is LOW, false otherwise
     */
    public boolean isLow() {
        return this == LOW;
    }
    
    /**
     * Gets the numerical value of the priority for comparison.
     * 
     * @return the numerical value, higher values indicate higher priority
     */
    public int getValue() {
        // HIGH > MEDIUM > LOW
        return ordinal() == 0 ? 2 : ordinal() == 1 ? 1 : 0;
    }
    
    /**
     * Compares priority values.
     * 
     * @param other the other priority level to compare with
     * @return a negative integer, zero, or a positive integer as this priority
     *         is less than, equal to, or greater than the specified priority
     */
    public int compareValueTo(Priority other) {
        // HIGH > MEDIUM > LOW
        return getValue() - other.getValue();
    }
    
    /**
     * Converts the string representation to its corresponding Priority enum.
     * Case-insensitive matching is supported.
     * 
     * @param value the string value to convert
     * @return the corresponding Priority enum or null if no match found
     */
    public static Priority fromString(String value) {
        if (value == null) {
            return null;
        }
        
        try {
            return valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            // TODO: Consider using a logger here
            return null;
        }
    }
}