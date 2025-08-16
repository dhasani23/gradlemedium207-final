package com.gradlemedium207.common;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Base Data Transfer Object that provides common fields and functionality for all DTOs.
 * Implements Serializable to ensure DTOs can be properly serialized/deserialized.
 */
public abstract class BaseDTO implements Serializable {

    private static final long serialVersionUID = 1L;
    
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String createdBy;
    private String updatedBy;

    /**
     * Default constructor
     */
    public BaseDTO() {
        // Default constructor required for serialization/deserialization
    }

    /**
     * Gets the creation timestamp
     *
     * @return The creation timestamp
     */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /**
     * Sets the creation timestamp
     *
     * @param createdAt The creation timestamp
     */
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    /**
     * Gets the last update timestamp
     *
     * @return The last update timestamp
     */
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    /**
     * Sets the last update timestamp
     *
     * @param updatedAt The last update timestamp
     */
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    /**
     * Gets the user who created this entity
     *
     * @return The creator username/identifier
     */
    public String getCreatedBy() {
        return createdBy;
    }

    /**
     * Sets the user who created this entity
     *
     * @param createdBy The creator username/identifier
     */
    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    /**
     * Gets the user who last updated this entity
     *
     * @return The updater username/identifier
     */
    public String getUpdatedBy() {
        return updatedBy;
    }

    /**
     * Sets the user who last updated this entity
     *
     * @param updatedBy The updater username/identifier
     */
    public void setUpdatedBy(String updatedBy) {
        this.updatedBy = updatedBy;
    }

    // TODO: Add common DTO methods as needed by the application
}