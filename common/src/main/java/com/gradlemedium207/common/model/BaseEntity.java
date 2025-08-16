package com.gradlemedium207.common.model;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

/**
 * Base entity class that provides common fields like id, createdDate, updatedDate, and version
 * for all entities in the system.
 * 
 * This abstract class is extended by all entity classes in the application to ensure
 * consistent tracking of common metadata.
 */
@MappedSuperclass
public abstract class BaseEntity implements Serializable {
    
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;
    
    @Column(name = "created_date", nullable = false)
    @Temporal(TemporalType.TIMESTAMP)
    private Date createdDate;
    
    @Column(name = "updated_date")
    @Temporal(TemporalType.TIMESTAMP)
    private Date updatedDate;
    
    @Version
    @Column(name = "version")
    private Long version;
    
    @Column(name = "created_by", length = 50)
    private String createdBy;
    
    @Column(name = "updated_by", length = 50)
    private String updatedBy;

    /**
     * Default constructor
     */
    public BaseEntity() {
        // Set the creation date to current time by default
        this.createdDate = new Date();
    }
    
    /**
     * Gets the entity ID
     *
     * @return the entity ID
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets the entity ID
     *
     * @param id the entity ID
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Gets the creation date
     *
     * @return the creation date
     */
    public Date getCreatedDate() {
        return createdDate;
    }

    /**
     * Sets the creation date
     *
     * @param createdDate the creation date
     */
    public void setCreatedDate(Date createdDate) {
        this.createdDate = createdDate;
    }

    /**
     * Gets the last update date
     *
     * @return the last update date
     */
    public Date getUpdatedDate() {
        return updatedDate;
    }

    /**
     * Sets the last update date
     *
     * @param updatedDate the last update date
     */
    public void setUpdatedDate(Date updatedDate) {
        this.updatedDate = updatedDate;
    }

    /**
     * Gets the version for optimistic locking
     *
     * @return the version number
     */
    public Long getVersion() {
        return version;
    }

    /**
     * Sets the version for optimistic locking
     *
     * @param version the version number
     */
    public void setVersion(Long version) {
        this.version = version;
    }

    /**
     * Gets the creator username
     *
     * @return the creator username
     */
    public String getCreatedBy() {
        return createdBy;
    }

    /**
     * Sets the creator username
     *
     * @param createdBy the creator username
     */
    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    /**
     * Gets the updater username
     *
     * @return the updater username
     */
    public String getUpdatedBy() {
        return updatedBy;
    }

    /**
     * Sets the updater username
     *
     * @param updatedBy the updater username
     */
    public void setUpdatedBy(String updatedBy) {
        this.updatedBy = updatedBy;
    }

    /**
     * Pre-persist lifecycle callback to set the creation date and update date
     * before an entity is persisted for the first time.
     */
    @PrePersist
    public void prePersist() {
        Date now = new Date();
        this.createdDate = now;
        this.updatedDate = now;
    }

    /**
     * Pre-update lifecycle callback to set the update date
     * before an entity is updated.
     */
    @PreUpdate
    public void preUpdate() {
        this.updatedDate = new Date();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        BaseEntity that = (BaseEntity) o;

        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : super.hashCode();
    }
}