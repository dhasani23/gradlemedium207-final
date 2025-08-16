package com.gradlemedium207.common.entity;

import java.util.Date;

/**
 * Base entity class that provides common fields for all entities in the system.
 * 
 * This class encapsulates standard auditing fields (creation date, last update date, 
 * version for optimistic locking) and user tracking fields that are common across 
 * all persistent entities in the application.
 * 
 * All domain entities should extend this class to inherit these common properties.
 */
public abstract class BaseEntity {
    
    /**
     * Primary key identifier for the entity.
     */
    private Long id;
    
    /**
     * Timestamp when the entity was created.
     */
    private Date createdDate;
    
    /**
     * Timestamp when the entity was last updated.
     */
    private Date updatedDate;
    
    /**
     * Version number for optimistic locking.
     * This field helps prevent concurrent modification conflicts by tracking
     * the number of updates to the entity.
     */
    private Long version;
    
    /**
     * Username or identifier of who created the entity.
     */
    private String createdBy;
    
    /**
     * Username or identifier of who last updated the entity.
     */
    private String updatedBy;
    
    /**
     * Default constructor.
     */
    protected BaseEntity() {
        // Initialize default values for new entities
        this.version = 0L;
        this.createdDate = new Date();
        this.updatedDate = new Date();
    }
    
    /**
     * Constructor with ID.
     * 
     * @param id The entity identifier
     */
    protected BaseEntity(Long id) {
        this();
        this.id = id;
    }

    /**
     * Gets the entity ID.
     * 
     * @return The primary key identifier
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets the entity ID.
     * 
     * @param id The primary key identifier to set
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Gets the creation date.
     * 
     * @return The timestamp when the entity was created
     */
    public Date getCreatedDate() {
        return createdDate;
    }

    /**
     * Sets the creation date.
     * 
     * @param createdDate The timestamp to set as creation date
     */
    public void setCreatedDate(Date createdDate) {
        this.createdDate = createdDate;
    }

    /**
     * Gets the last update date.
     * 
     * @return The timestamp when the entity was last updated
     */
    public Date getUpdatedDate() {
        return updatedDate;
    }

    /**
     * Sets the last update date.
     * 
     * @param updatedDate The timestamp to set as last update date
     */
    public void setUpdatedDate(Date updatedDate) {
        this.updatedDate = updatedDate;
    }

    /**
     * Gets the version for optimistic locking.
     * 
     * @return The version number
     */
    public Long getVersion() {
        return version;
    }

    /**
     * Sets the version for optimistic locking.
     * 
     * @param version The version number to set
     */
    public void setVersion(Long version) {
        this.version = version;
    }

    /**
     * Gets the creator username.
     * 
     * @return The username or identifier of who created the entity
     */
    public String getCreatedBy() {
        return createdBy;
    }

    /**
     * Sets the creator username.
     * 
     * @param createdBy The username or identifier to set as creator
     */
    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    /**
     * Gets the updater username.
     * 
     * @return The username or identifier of who last updated the entity
     */
    public String getUpdatedBy() {
        return updatedBy;
    }

    /**
     * Sets the updater username.
     * 
     * @param updatedBy The username or identifier to set as updater
     */
    public void setUpdatedBy(String updatedBy) {
        this.updatedBy = updatedBy;
    }
    
    /**
     * Sets the creation date using a LocalDateTime object.
     * This is a convenience method for working with Java 8 time API.
     * 
     * @param createdAt The LocalDateTime to set as creation date
     */
    public void setCreatedAt(java.time.LocalDateTime createdAt) {
        this.createdDate = createdAt != null ? java.util.Date.from(
            createdAt.atZone(java.time.ZoneId.systemDefault()).toInstant()) : null;
    }
    
    /**
     * Sets the update date using a LocalDateTime object.
     * This is a convenience method for working with Java 8 time API.
     * 
     * @param updatedAt The LocalDateTime to set as update date
     */
    public void setUpdatedAt(java.time.LocalDateTime updatedAt) {
        this.updatedDate = updatedAt != null ? java.util.Date.from(
            updatedAt.atZone(java.time.ZoneId.systemDefault()).toInstant()) : null;
    }
    
    /**
     * Pre-update lifecycle callback method.
     * Updates the updatedDate field before any update operation.
     * 
     * This method should be called before saving an entity or annotated
     * with a pre-update annotation in JPA implementations.
     */
    public void preUpdate() {
        this.updatedDate = new Date();
    }
    
    /**
     * Checks if the entity is new (not yet persisted).
     * 
     * @return true if the entity has not been persisted yet, false otherwise
     */
    public boolean isNew() {
        return this.id == null;
    }

    /**
     * Increments the version number.
     * This is typically called during update operations.
     * 
     * @return The incremented version number
     */
    public Long incrementVersion() {
        if (this.version == null) {
            this.version = 0L;
        }
        this.version++;
        return this.version;
    }
    
    // FIXME: Consider adding equals and hashCode methods based on the id field
    
    // TODO: Add appropriate JPA annotations when integrating with a persistence framework
    
    @Override
    public String toString() {
        return getClass().getSimpleName() + "[id=" + id + 
               ", createdDate=" + createdDate + 
               ", updatedDate=" + updatedDate + 
               ", version=" + version + "]";
    }
}