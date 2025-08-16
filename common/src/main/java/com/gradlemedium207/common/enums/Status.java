package com.gradlemedium207.common.enums;

/**
 * Enumeration for common status values used across different entities in the system.
 * This enum represents the lifecycle states that entities can have.
 * 
 * @since 1.0
 */
public enum Status {
    
    /**
     * Active status indicating the entity is currently active and operational.
     * Entities with this status are fully functional and accessible.
     */
    ACTIVE,
    
    /**
     * Inactive status indicating the entity is temporarily inactive but not deleted.
     * Entities with this status still exist in the system but are not currently operational.
     */
    INACTIVE,
    
    /**
     * Pending status indicating the entity is awaiting approval or processing.
     * Entities with this status are in a transitional state before becoming active.
     */
    PENDING,
    
    /**
     * Deleted status indicating the entity has been soft-deleted.
     * Entities with this status are logically deleted but still maintained in the database.
     */
    DELETED;
    
    /**
     * Returns a string representation of this Status.
     * 
     * @return the name of this enum constant
     */
    @Override
    public String toString() {
        return this.name();
    }
    
    /**
     * Safely converts a string to Status enum.
     * Returns null if the conversion fails instead of throwing an exception.
     * 
     * @param statusStr the string to convert to Status
     * @return the corresponding Status or null if conversion fails
     */
    public static Status fromString(String statusStr) {
        if (statusStr == null) {
            return null;
        }
        
        try {
            return Status.valueOf(statusStr.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            // FIXME: Consider whether to log this conversion failure
            return null;
        }
    }
    
    /**
     * Checks if the current status is considered active for business operations.
     * Currently only ACTIVE status is considered active.
     * 
     * @return true if the status is operational, false otherwise
     */
    public boolean isActive() {
        return this == ACTIVE;
    }
    
    /**
     * Checks if the current status is considered inactive but not deleted.
     * 
     * @return true if the status is INACTIVE, false otherwise
     */
    public boolean isInactive() {
        return this == INACTIVE;
    }
    
    /**
     * Checks if the entity is in a transitional state.
     * 
     * @return true if the status is PENDING, false otherwise
     */
    public boolean isPending() {
        return this == PENDING;
    }
    
    /**
     * Checks if the entity has been soft-deleted.
     * 
     * @return true if the status is DELETED, false otherwise
     */
    public boolean isDeleted() {
        return this == DELETED;
    }
    
    /**
     * TODO: Consider adding additional business logic methods for status transitions
     * e.g., canTransitionTo(Status newStatus)
     */
}