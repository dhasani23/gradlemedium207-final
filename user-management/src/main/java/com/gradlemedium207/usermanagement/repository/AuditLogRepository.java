package com.gradlemedium207.usermanagement.repository;

import com.gradlemedium207.usermanagement.model.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository interface for AuditLog entity data access operations.
 * 
 * Provides methods for querying audit log entries based on various criteria
 * such as user ID, action type, and timestamp ranges. This repository supports
 * the audit logging functionality of the user management system.
 */
@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    
    /**
     * Find all audit logs associated with a specific user.
     * 
     * @param userId The ID of the user whose actions should be retrieved
     * @return A list of audit log entries for the specified user
     */
    List<AuditLog> findByUserId(Long userId);
    
    /**
     * Find all audit logs for a specific type of action.
     * 
     * @param action The action type to search for (e.g., "LOGIN", "UPDATE_PROFILE")
     * @return A list of audit log entries matching the specified action
     */
    List<AuditLog> findByAction(String action);
    
    /**
     * Find audit logs that occurred within a specified time range.
     * 
     * @param startTime The beginning of the time range
     * @param endTime The end of the time range
     * @return A list of audit log entries within the specified time range
     */
    List<AuditLog> findByTimestampBetween(LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * Find audit logs for a specific user and action type.
     * 
     * @param userId The ID of the user
     * @param action The action type
     * @return A list of matching audit log entries
     */
    List<AuditLog> findByUserIdAndAction(Long userId, String action);
    
    /**
     * Find audit logs for a specific user within a time range.
     * 
     * @param userId The ID of the user
     * @param startTime The beginning of the time range
     * @param endTime The end of the time range
     * @return A list of matching audit log entries
     */
    List<AuditLog> findByUserIdAndTimestampBetween(Long userId, LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * Find audit logs for a specific action type within a time range.
     * 
     * @param action The action type
     * @param startTime The beginning of the time range
     * @param endTime The end of the time range
     * @return A list of matching audit log entries
     */
    List<AuditLog> findByActionAndTimestampBetween(String action, LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * Find all failed audit log entries (where success = false).
     * 
     * @return A list of failed audit log entries
     */
    List<AuditLog> findBySuccessFalse();
    
    /**
     * Find all successful audit log entries (where success = true).
     * 
     * @return A list of successful audit log entries
     */
    List<AuditLog> findBySuccessTrue();
    
    /**
     * Find audit logs related to a specific resource.
     * 
     * @param resource The resource identifier
     * @return A list of audit log entries for the specified resource
     */
    List<AuditLog> findByResource(String resource);
    
    // TODO: Add methods for pagination and sorting of audit log queries
    
    // FIXME: Consider adding methods with custom JPQL for more complex audit log analytics
}