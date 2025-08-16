package com.gradlemedium207.usermanagement.repository;

import com.gradlemedium207.usermanagement.model.UserSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for UserSession entity data access operations.
 * 
 * This repository provides methods for managing user sessions, including finding sessions
 * by session ID, retrieving active sessions for a user, and updating session statuses.
 */
@Repository
public interface UserSessionRepository extends JpaRepository<UserSession, Long> {
    
    /**
     * Find a user session by its unique session identifier
     * 
     * @param sessionId The session identifier to search for
     * @return An Optional containing the user session if found, otherwise empty
     */
    Optional<UserSession> findBySessionId(String sessionId);
    
    /**
     * Find all active sessions for a specific user
     * 
     * @param userId The ID of the user to find active sessions for
     * @return List of active user sessions for the specified user
     */
    List<UserSession> findByUserIdAndIsActiveTrue(Long userId);
    
    /**
     * Update the active status for all sessions belonging to a specific user
     * 
     * @param userId The ID of the user whose sessions need updating
     * @param isActive The new active status to set
     */
    @Modifying
    @Transactional
    @Query("UPDATE UserSession us SET us.isActive = :isActive WHERE us.user.id = :userId")
    void updateIsActiveByUserId(@Param("userId") Long userId, @Param("isActive") Boolean isActive);
    
    /**
     * Find all active sessions
     * 
     * @return List of all active sessions across users
     */
    List<UserSession> findByIsActiveTrue();
    
    /**
     * Find sessions that have been active since a specified time
     * 
     * @param userId The ID of the user to check sessions for
     * @return Count of active sessions for the user
     */
    @Query("SELECT COUNT(us) FROM UserSession us WHERE us.user.id = :userId AND us.isActive = true")
    Long countActiveSessionsByUserId(@Param("userId") Long userId);
    
    /**
     * Invalidate (set isActive to false) a specific session
     * 
     * @param sessionId The session ID to invalidate
     * @return Number of affected rows
     */
    @Modifying
    @Transactional
    @Query("UPDATE UserSession us SET us.isActive = false WHERE us.sessionId = :sessionId")
    int invalidateSession(@Param("sessionId") String sessionId);
    
    /**
     * Check if a user has any active sessions
     * 
     * @param userId The ID of the user to check
     * @return true if the user has any active sessions, false otherwise
     */
    boolean existsByUserIdAndIsActiveTrue(Long userId);
    
    /**
     * Delete all expired sessions for a user
     * 
     * TODO: Implement logic to handle expired sessions based on lastAccessTime
     * FIXME: Current implementation doesn't check for actual expiration timestamp
     */
    @Modifying
    @Transactional
    @Query("DELETE FROM UserSession us WHERE us.user.id = :userId AND us.isActive = false")
    void deleteExpiredSessionsByUserId(@Param("userId") Long userId);
}