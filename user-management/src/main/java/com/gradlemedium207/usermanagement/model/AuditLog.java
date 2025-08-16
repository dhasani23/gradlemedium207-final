package com.gradlemedium207.usermanagement.model;

import com.gradlemedium207.common.entity.BaseEntity;

import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * Entity for logging user activities and audit trails.
 * 
 * This class stores detailed records of user actions within the system,
 * capturing information such as the action performed, affected resource,
 * and context details like IP address and user agent.
 * 
 * The audit log is essential for security monitoring, compliance requirements,
 * and activity tracking within the application.
 */
@Entity
@Table(name = "audit_logs")
public class AuditLog extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;
    
    @Column(name = "action", nullable = false)
    private String action;
    
    @Column(name = "resource")
    private String resource;
    
    @Column(name = "timestamp", nullable = false)
    private LocalDateTime timestamp;
    
    @Column(name = "ip_address")
    private String ipAddress;
    
    @Column(name = "user_agent")
    private String userAgent;
    
    @Column(name = "details", length = 4000)
    private String details;
    
    @Column(name = "success")
    private Boolean success;
    
    /**
     * Default constructor
     */
    public AuditLog() {
        // Initialize timestamp to current time by default
        this.timestamp = LocalDateTime.now();
        this.success = true;
    }
    
    /**
     * Constructor with basic audit information
     * 
     * @param user The user who performed the action
     * @param action The action that was performed
     * @param resource The resource that was affected
     */
    public AuditLog(User user, String action, String resource) {
        this();
        this.user = user;
        this.action = action;
        this.resource = resource;
    }

    /**
     * Gets the audit log's ID
     * 
     * @return the ID
     */
    @Override
    public Long getId() {
        return super.getId();
    }

    /**
     * Sets the audit log's ID
     * 
     * @param id the ID to set
     */
    @Override
    public void setId(Long id) {
        super.setId(id);
    }

    /**
     * Gets the user who performed the action
     * 
     * @return the user
     */
    public User getUser() {
        return user;
    }

    /**
     * Sets the user who performed the action
     * 
     * @param user the user to set
     */
    public void setUser(User user) {
        this.user = user;
    }

    /**
     * Gets the action that was performed
     * 
     * @return the action
     */
    public String getAction() {
        return action;
    }

    /**
     * Sets the action that was performed
     * 
     * @param action the action to set
     */
    public void setAction(String action) {
        this.action = action;
    }

    /**
     * Gets the resource that was affected
     * 
     * @return the resource
     */
    public String getResource() {
        return resource;
    }

    /**
     * Sets the resource that was affected
     * 
     * @param resource the resource to set
     */
    public void setResource(String resource) {
        this.resource = resource;
    }

    /**
     * Gets the timestamp when the action occurred
     * 
     * @return the timestamp
     */
    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    /**
     * Sets the timestamp when the action occurred
     * 
     * @param timestamp the timestamp to set
     */
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    /**
     * Gets the IP address from which the action was performed
     * 
     * @return the IP address
     */
    public String getIpAddress() {
        return ipAddress;
    }

    /**
     * Sets the IP address from which the action was performed
     * 
     * @param ipAddress the IP address to set
     */
    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    /**
     * Gets the user agent string
     * 
     * @return the user agent
     */
    public String getUserAgent() {
        return userAgent;
    }

    /**
     * Sets the user agent string
     * 
     * @param userAgent the user agent to set
     */
    public void setUserAgent(String userAgent) {
        this.userAgent = userAgent;
    }

    /**
     * Gets additional details about the action
     * 
     * @return the details
     */
    public String getDetails() {
        return details;
    }

    /**
     * Sets additional details about the action
     * 
     * @param details the details to set
     */
    public void setDetails(String details) {
        this.details = details;
    }

    /**
     * Gets whether the action was successful
     * 
     * @return true if the action was successful, false otherwise
     */
    public Boolean getSuccess() {
        return success;
    }

    /**
     * Sets whether the action was successful
     * 
     * @param success the success status to set
     */
    public void setSuccess(Boolean success) {
        this.success = success;
    }
    
    /**
     * Utility method to create a basic audit log entry
     * 
     * @param user The user who performed the action
     * @param action The action that was performed
     * @param resource The resource that was affected
     * @return A new AuditLog instance
     */
    public static AuditLog createLog(User user, String action, String resource) {
        return new AuditLog(user, action, resource);
    }
    
    /**
     * Utility method to create a failed audit log entry
     * 
     * @param user The user who performed the action
     * @param action The action that was performed
     * @param resource The resource that was affected
     * @param details Details about the failure
     * @return A new AuditLog instance with success set to false
     */
    public static AuditLog createFailedLog(User user, String action, String resource, String details) {
        AuditLog log = new AuditLog(user, action, resource);
        log.setSuccess(false);
        log.setDetails(details);
        return log;
    }
    
    /**
     * Builds a condensed representation of this audit log entry
     * 
     * @return A string representation of the audit log entry
     */
    public String getSummary() {
        StringBuilder sb = new StringBuilder();
        String username = (user != null) ? user.getUsername() : "anonymous";
        
        sb.append(username)
          .append(" ")
          .append(action)
          .append(" ")
          .append(resource);
          
        if (!success) {
            sb.append(" (FAILED)");
        }
        
        return sb.toString();
    }
    
    // TODO: Add index on timestamp column for efficient query by date range
    
    // FIXME: Consider adding a reference to the affected entity ID for more specific tracking
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        
        AuditLog auditLog = (AuditLog) o;
        return getId() != null && getId().equals(auditLog.getId());
    }
    
    @Override
    public int hashCode() {
        // Use a constant value for entity with null id
        return getId() == null ? 31 : getId().hashCode();
    }
    
    @Override
    public String toString() {
        return "AuditLog{" +
                "id=" + getId() +
                ", user=" + (user != null ? user.getUsername() : "null") +
                ", action='" + action + '\'' +
                ", resource='" + resource + '\'' +
                ", timestamp=" + timestamp +
                ", success=" + success +
                '}';
    }
}