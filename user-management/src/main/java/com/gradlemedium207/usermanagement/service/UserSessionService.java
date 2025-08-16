package com.gradlemedium207.usermanagement.service;

import com.gradlemedium207.usermanagement.model.User;
import com.gradlemedium207.usermanagement.model.UserSession;
import com.gradlemedium207.usermanagement.repository.UserRepository;
import com.gradlemedium207.usermanagement.repository.UserSessionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Service managing user sessions and session lifecycle.
 * 
 * This service provides functionality for creating, validating, updating, and
 * invalidating user sessions. It also supports querying active sessions for a user
 * and implementing session timeout policies.
 */
@Service
@Transactional
public class UserSessionService {
    
    private static final Logger logger = LoggerFactory.getLogger(UserSessionService.class);
    
    private final UserSessionRepository userSessionRepository;
    private final UserRepository userRepository;
    private final AuditLogService auditLogService;
    
    @Value("${session.timeout.minutes:30}")
    private int sessionTimeoutMinutes;
    
    /**
     * Constructs a new UserSessionService with required dependencies
     * 
     * @param userSessionRepository Repository for user session entities
     * @param userRepository Repository for user entities
     * @param auditLogService Service for audit logging
     */
    @Autowired
    public UserSessionService(UserSessionRepository userSessionRepository,
                             UserRepository userRepository,
                             AuditLogService auditLogService) {
        this.userSessionRepository = userSessionRepository;
        this.userRepository = userRepository;
        this.auditLogService = auditLogService;
    }
    
    /**
     * Create a new user session
     * 
     * @param userId The ID of the user to create a session for
     * @param sessionId The unique session identifier
     * @param ipAddress The IP address of the client
     * @param userAgent The user agent string of the client
     * @return The created UserSession object
     */
    @Transactional
    public UserSession createSession(Long userId, String sessionId, String ipAddress, String userAgent) {
        try {
            User user = userRepository.findOne(userId);
            if (user == null) {
                logger.error("Failed to create session: User not found with ID {}", userId);
                throw new IllegalArgumentException("User not found with ID: " + userId);
            }
            
            // Check if session ID already exists
            Optional<UserSession> existingSession = userSessionRepository.findBySessionId(sessionId);
            if (existingSession.isPresent()) {
                logger.warn("Session ID already exists: {}, invalidating old session", sessionId);
                invalidateSession(sessionId);
            }
            
            // Create new session
            UserSession session = new UserSession(user, sessionId, ipAddress, userAgent);
            session = userSessionRepository.save(session);
            
            // Log session creation
            auditLogService.logUserAction(
                userId, 
                "SESSION_CREATE", 
                "USER_SESSION", 
                true
            );
            
            logger.info("Created new session for user {} with session ID {}", userId, sessionId);
            return session;
            
        } catch (Exception e) {
            logger.error("Error creating user session: {}", e.getMessage(), e);
            auditLogService.logUserAction(userId, "SESSION_CREATE", "USER_SESSION", false);
            throw new RuntimeException("Failed to create user session", e);
        }
    }
    
    /**
     * Update last access time for a session
     * 
     * @param sessionId The session identifier to update
     */
    @Transactional
    public void updateSessionAccess(String sessionId) {
        try {
            Optional<UserSession> sessionOpt = userSessionRepository.findBySessionId(sessionId);
            if (!sessionOpt.isPresent()) {
                logger.warn("Cannot update access time: Session not found with ID {}", sessionId);
                return;
            }
            
            UserSession session = sessionOpt.get();
            // Skip update if session is not active
            if (!session.isActive()) {
                logger.debug("Attempted to update access time for inactive session: {}", sessionId);
                return;
            }
            
            // Update last access time
            session.updateLastAccess();
            userSessionRepository.save(session);
            logger.debug("Updated access time for session {}", sessionId);
            
        } catch (Exception e) {
            logger.error("Error updating session access time: {}", e.getMessage(), e);
            // Don't throw exception to prevent disrupting user experience for a non-critical operation
        }
    }
    
    /**
     * Invalidate a user session
     * 
     * @param sessionId The session identifier to invalidate
     */
    @Transactional
    public void invalidateSession(String sessionId) {
        try {
            Optional<UserSession> sessionOpt = userSessionRepository.findBySessionId(sessionId);
            if (!sessionOpt.isPresent()) {
                logger.warn("Cannot invalidate session: Session not found with ID {}", sessionId);
                return;
            }
            
            UserSession session = sessionOpt.get();
            if (!session.isActive()) {
                logger.debug("Session already invalidated: {}", sessionId);
                return;
            }
            
            // Invalidate the session
            session.invalidate();
            userSessionRepository.save(session);
            
            // Log session invalidation
            Long userId = session.getUser().getId();
            auditLogService.logUserAction(
                userId,
                "SESSION_INVALIDATE",
                "USER_SESSION",
                true
            );
            
            logger.info("Invalidated session {} for user {}", sessionId, session.getUser().getId());
            
        } catch (Exception e) {
            logger.error("Error invalidating session {}: {}", sessionId, e.getMessage(), e);
            // We can use repository's direct invalidation method as a fallback
            try {
                int affected = userSessionRepository.invalidateSession(sessionId);
                if (affected > 0) {
                    logger.info("Invalidated session {} using direct repository call", sessionId);
                }
            } catch (Exception ex) {
                logger.error("Failed to invalidate session using fallback method: {}", ex.getMessage());
            }
        }
    }
    
    /**
     * Invalidate all sessions for a user
     * 
     * @param userId The ID of the user whose sessions should be invalidated
     */
    @Transactional
    public void invalidateAllUserSessions(Long userId) {
        try {
            // Get all active sessions for the user
            List<UserSession> activeSessions = userSessionRepository.findByUserIdAndIsActiveTrue(userId);
            if (activeSessions.isEmpty()) {
                logger.debug("No active sessions found for user {}", userId);
                return;
            }
            
            // Invalidate each session individually
            for (UserSession session : activeSessions) {
                session.invalidate();
                userSessionRepository.save(session);
                logger.debug("Invalidated session {} for user {}", session.getSessionId(), userId);
            }
            
            // Log the bulk invalidation
            auditLogService.logUserActionWithDetails(
                userId,
                "SESSION_INVALIDATE_ALL",
                "USER_SESSION",
                "Invalidated " + activeSessions.size() + " active sessions",
                true
            );
            
            logger.info("Invalidated {} sessions for user {}", activeSessions.size(), userId);
            
        } catch (Exception e) {
            logger.error("Error invalidating all sessions for user {}: {}", userId, e.getMessage(), e);
            
            // Fallback using repository method
            try {
                userSessionRepository.updateIsActiveByUserId(userId, false);
                logger.info("Invalidated all sessions for user {} using direct repository call", userId);
                auditLogService.logUserAction(userId, "SESSION_INVALIDATE_ALL", "USER_SESSION", true);
            } catch (Exception ex) {
                logger.error("Failed to invalidate sessions using fallback method: {}", ex.getMessage());
                auditLogService.logUserAction(userId, "SESSION_INVALIDATE_ALL", "USER_SESSION", false);
            }
        }
    }
    
    /**
     * Get all active sessions for a user
     * 
     * @param userId The ID of the user
     * @return List of active UserSession objects
     */
    @Transactional(readOnly = true)
    public List<UserSession> getActiveUserSessions(Long userId) {
        try {
            List<UserSession> sessions = userSessionRepository.findByUserIdAndIsActiveTrue(userId);
            
            // Filter out any expired sessions
            List<UserSession> activeSessions = sessions.stream()
                .filter(s -> !s.isExpired(sessionTimeoutMinutes))
                .collect(java.util.stream.Collectors.toList());
            
            // If we found expired sessions that are still marked as active, clean them up
            if (sessions.size() > activeSessions.size()) {
                logger.debug("Found {} expired sessions for user {}, cleaning up", 
                           sessions.size() - activeSessions.size(), userId);
                
                sessions.stream()
                    .filter(s -> s.isExpired(sessionTimeoutMinutes))
                    .forEach(s -> {
                        s.invalidate();
                        userSessionRepository.save(s);
                    });
            }
            
            return activeSessions;
            
        } catch (Exception e) {
            logger.error("Error retrieving active sessions for user {}: {}", userId, e.getMessage(), e);
            return Collections.emptyList();
        }
    }
    
    /**
     * Check if a session is valid
     * 
     * A session is considered valid if it:
     * 1. Exists in the database
     * 2. Is marked as active
     * 3. Has not expired based on the configured timeout
     * 
     * @param sessionId The session identifier to check
     * @return true if the session is valid, false otherwise
     */
    @Transactional(readOnly = true)
    public Boolean isSessionValid(String sessionId) {
        try {
            if (sessionId == null || sessionId.trim().isEmpty()) {
                return false;
            }
            
            Optional<UserSession> sessionOpt = userSessionRepository.findBySessionId(sessionId);
            if (!sessionOpt.isPresent()) {
                return false;
            }
            
            UserSession session = sessionOpt.get();
            
            // Check if session is marked as active
            if (!session.isActive()) {
                return false;
            }
            
            // Check if session has expired based on last access time
            if (session.isExpired(sessionTimeoutMinutes)) {
                // Session has expired, invalidate it
                invalidateSession(sessionId);
                return false;
            }
            
            return true;
            
        } catch (Exception e) {
            logger.error("Error checking session validity: {}", e.getMessage(), e);
            return false;
        }
    }
    
    /**
     * Get the count of active sessions for a user
     * 
     * @param userId The ID of the user
     * @return The number of active sessions
     */
    @Transactional(readOnly = true)
    public Long getActiveSessionCount(Long userId) {
        try {
            return userSessionRepository.countActiveSessionsByUserId(userId);
        } catch (Exception e) {
            logger.error("Error counting active sessions for user {}: {}", userId, e.getMessage(), e);
            return 0L;
        }
    }
    
    /**
     * Clean up expired sessions for a user
     * 
     * @param userId The ID of the user
     */
    @Transactional
    public void cleanupExpiredSessions(Long userId) {
        try {
            // Get all sessions for the user
            List<UserSession> sessions = getActiveUserSessions(userId);
            
            // Sessions already filtered in getActiveUserSessions, but we need to clean up any that were invalidated
            userSessionRepository.deleteExpiredSessionsByUserId(userId);
            
            logger.debug("Cleaned up expired sessions for user {}", userId);
            
        } catch (Exception e) {
            logger.error("Error cleaning up expired sessions for user {}: {}", userId, e.getMessage(), e);
        }
    }
    
    /**
     * Find a user session by session ID
     * 
     * @param sessionId The session ID to look up
     * @return Optional containing the session if found
     */
    @Transactional(readOnly = true)
    public Optional<UserSession> findBySessionId(String sessionId) {
        return userSessionRepository.findBySessionId(sessionId);
    }
    
    /**
     * Set the session timeout in minutes
     * 
     * @param timeoutMinutes The timeout value in minutes
     */
    public void setSessionTimeoutMinutes(int timeoutMinutes) {
        if (timeoutMinutes <= 0) {
            logger.warn("Invalid session timeout value: {}. Using default.", timeoutMinutes);
        } else {
            this.sessionTimeoutMinutes = timeoutMinutes;
            logger.info("Session timeout set to {} minutes", timeoutMinutes);
        }
    }
    
    // TODO: Implement periodic cleanup job for all expired sessions
    
    // FIXME: Improve session expiration handling to consider both absolute and idle timeouts
}