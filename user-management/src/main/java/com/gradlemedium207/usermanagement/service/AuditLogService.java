package com.gradlemedium207.usermanagement.service;

import com.gradlemedium207.usermanagement.model.AuditLog;
import com.gradlemedium207.usermanagement.repository.AuditLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * Service for handling audit logging in the user management module.
 * Records security events like login attempts, password changes, etc.
 */
@Service
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    /**
     * Constructor with dependency injection
     * 
     * @param auditLogRepository Repository for audit logs
     */
    @Autowired
    public AuditLogService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    /**
     * Records a general user action for audit purposes
     * 
     * @param userId The ID of the user on whom the action was performed
     * @param action The type of action performed
     * @param entityType The type of entity involved (e.g., "User", "Role", etc.)
     * @param success Whether the action was successful or not
     */
    public void logUserAction(Long userId, String action, String entityType, boolean success) {
        AuditLog log = new AuditLog();
        log.setAction(action);
        log.setResource(entityType);
        log.setTimestamp(LocalDateTime.now());
        log.setSuccess(success);
        log.setDetails("Action " + (success ? "successful" : "failed") + " on " + entityType);
        
        try {
            auditLogRepository.save(log);
        } catch (Exception e) {
            // Log error but don't fail the operation
            System.err.println("Failed to save audit log: " + e.getMessage());
        }
    }

    /**
     * Records a successful authentication event
     * 
     * @param username The username that was authenticated
     * @param ipAddress The IP address from which the authentication occurred (may be null)
     * @param userAgent The user agent string (may be null)
     */
    public void recordAuthSuccess(String username, String ipAddress, String userAgent) {
        AuditLog log = new AuditLog();
        // We'll store username in details since we don't have a direct username field
        log.setAction("AUTH_SUCCESS");
        log.setResource("USER_AUTH");
        log.setTimestamp(LocalDateTime.now());
        log.setIpAddress(ipAddress);
        log.setUserAgent(userAgent);
        log.setDetails("Successful authentication for user: " + username);
        
        try {
            auditLogRepository.save(log);
        } catch (Exception e) {
            // Log error but don't fail the authentication
            System.err.println("Failed to save audit log: " + e.getMessage());
        }
    }

    /**
     * Records a failed authentication event
     * 
     * @param username The username that failed authentication
     * @param ipAddress The IP address from which the authentication was attempted (may be null)
     * @param userAgent The user agent string (may be null)
     * @param reason The reason for the failure
     */
    public void recordAuthFailure(String username, String ipAddress, String userAgent, String reason) {
        AuditLog log = new AuditLog();
        log.setAction("AUTH_FAILURE");
        log.setResource("USER_AUTH");
        log.setTimestamp(LocalDateTime.now());
        log.setIpAddress(ipAddress);
        log.setUserAgent(userAgent);
        log.setDetails("Authentication failed for user: " + username + " - Reason: " + reason);
        log.setSuccess(false);
        
        try {
            auditLogRepository.save(log);
        } catch (Exception e) {
            // Log error but don't fail the authentication process
            System.err.println("Failed to save audit log: " + e.getMessage());
        }
    }

    /**
     * Records a password change event
     * 
     * @param username The username whose password was changed
     * @param ipAddress The IP address from which the change was made (may be null)
     * @param userAgent The user agent string (may be null)
     * @param isReset Whether this was a password reset (true) or normal change (false)
     */
    public void recordPasswordChange(String username, String ipAddress, String userAgent, boolean isReset) {
        AuditLog log = new AuditLog();
        log.setAction(isReset ? "PASSWORD_RESET" : "PASSWORD_CHANGE");
        log.setResource("USER_PASSWORD");
        log.setTimestamp(LocalDateTime.now());
        log.setIpAddress(ipAddress);
        log.setUserAgent(userAgent);
        log.setDetails(isReset ? "Password was reset for user: " + username : "Password was changed for user: " + username);
        
        try {
            auditLogRepository.save(log);
        } catch (Exception e) {
            // Log error but don't fail the password change
            System.err.println("Failed to save audit log: " + e.getMessage());
        }
    }

    /**
     * Records an account creation event
     * 
     * @param username The username of the created account
     * @param ipAddress The IP address from which the account was created (may be null)
     * @param userAgent The user agent string (may be null)
     */
    public void recordAccountCreation(String username, String ipAddress, String userAgent) {
        AuditLog log = new AuditLog();
        log.setAction("ACCOUNT_CREATION");
        log.setResource("USER");
        log.setTimestamp(LocalDateTime.now());
        log.setIpAddress(ipAddress);
        log.setUserAgent(userAgent);
        log.setDetails("User account created: " + username);
        
        try {
            auditLogRepository.save(log);
        } catch (Exception e) {
            // Log error but don't fail the account creation
            System.err.println("Failed to save audit log: " + e.getMessage());
        }
    }
    
    /**
     * Records a role change event
     * 
     * @param username The username whose roles were changed
     * @param changedBy The username who made the change
     * @param roleChanges Description of the role changes
     */
    public void recordRoleChange(String username, String changedBy, String roleChanges) {
        AuditLog log = new AuditLog();
        log.setAction("ROLE_CHANGE");
        log.setResource("USER_ROLE");
        log.setTimestamp(LocalDateTime.now());
        log.setDetails("Roles changed for user: " + username + " by " + changedBy + ": " + roleChanges);
        
        try {
            auditLogRepository.save(log);
        } catch (Exception e) {
            // Log error but don't fail the role change
            System.err.println("Failed to save audit log: " + e.getMessage());
        }
    }
    
    /**
     * Log system events that are not tied to a specific user
     * 
     * @param eventType Type of event
     * @param entityType Type of entity affected
     * @param details Additional details about the event
     * @param success Whether the event was successful
     */
    public void logSystemEvent(String eventType, String entityType, String details, boolean success) {
        AuditLog log = new AuditLog();
        log.setAction(eventType);
        log.setResource(entityType);
        log.setTimestamp(LocalDateTime.now());
        log.setDetails(details);
        log.setSuccess(success);
        
        try {
            auditLogRepository.save(log);
        } catch (Exception e) {
            // Log error but don't fail the operation
            System.err.println("Failed to save system event log: " + e.getMessage());
        }
    }
    
    /**
     * Log detailed user actions with additional context
     * 
     * @param userId User ID who performed the action
     * @param action Type of action
     * @param entityType Type of entity affected
     * @param details Additional details
     * @param success Whether the action was successful
     */
    public void logUserActionWithDetails(Long userId, String action, String entityType, String details, boolean success) {
        AuditLog log = new AuditLog();
        log.setAction(action);
        log.setResource(entityType);
        log.setTimestamp(LocalDateTime.now());
        log.setDetails("User ID: " + userId + " - " + details);
        log.setSuccess(success);
        
        try {
            auditLogRepository.save(log);
        } catch (Exception e) {
            // Log error but don't fail the operation
            System.err.println("Failed to save detailed user action log: " + e.getMessage());
        }
    }
}