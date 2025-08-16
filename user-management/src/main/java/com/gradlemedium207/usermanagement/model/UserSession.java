package com.gradlemedium207.usermanagement.model;

import com.gradlemedium207.common.entity.BaseEntity;

import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * Entity representing active user sessions and session management.
 * 
 * This class maintains information about active user sessions including the
 * associated user, session identifier, temporal data, and client information.
 * It provides methods to manage the session lifecycle.
 */
@Entity
@Table(name = "user_sessions")
public class UserSession extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @Column(name = "session_id", nullable = false, unique = true)
    private String sessionId;
    
    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;
    
    @Column(name = "last_access_time", nullable = false)
    private LocalDateTime lastAccessTime;
    
    @Column(name = "ip_address")
    private String ipAddress;
    
    @Column(name = "user_agent")
    private String userAgent;
    
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    /**
     * Default constructor required by JPA
     */
    public UserSession() {
        // Required by JPA
    }
    
    /**
     * Constructor for creating a new user session
     * 
     * @param user The associated user
     * @param sessionId The unique session identifier
     * @param ipAddress The IP address of the client
     * @param userAgent The user agent string of the client
     */
    public UserSession(User user, String sessionId, String ipAddress, String userAgent) {
        this.user = user;
        this.sessionId = sessionId;
        this.ipAddress = ipAddress;
        this.userAgent = userAgent;
        this.startTime = LocalDateTime.now();
        this.lastAccessTime = LocalDateTime.now();
    }

    /**
     * Get the session's ID
     * 
     * @return The primary key identifier
     */
    @Override
    public Long getId() {
        return id;
    }

    /**
     * Set the session's ID
     * 
     * @param id The primary key identifier to set
     */
    @Override
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Get the associated user
     * 
     * @return The user entity
     */
    public User getUser() {
        return user;
    }

    /**
     * Set the associated user
     * 
     * @param user The user entity to set
     */
    public void setUser(User user) {
        this.user = user;
    }

    /**
     * Get the session ID
     * 
     * @return The unique session identifier
     */
    public String getSessionId() {
        return sessionId;
    }

    /**
     * Set the session ID
     * 
     * @param sessionId The unique session identifier to set
     */
    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    /**
     * Get the session start time
     * 
     * @return The timestamp when the session started
     */
    public LocalDateTime getStartTime() {
        return startTime;
    }

    /**
     * Set the session start time
     * 
     * @param startTime The timestamp to set as the start time
     */
    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    /**
     * Get the last access time
     * 
     * @return The timestamp when the session was last accessed
     */
    public LocalDateTime getLastAccessTime() {
        return lastAccessTime;
    }

    /**
     * Set the last access time
     * 
     * @param lastAccessTime The timestamp to set as the last access time
     */
    public void setLastAccessTime(LocalDateTime lastAccessTime) {
        this.lastAccessTime = lastAccessTime;
    }

    /**
     * Get the IP address
     * 
     * @return The IP address of the client
     */
    public String getIpAddress() {
        return ipAddress;
    }

    /**
     * Set the IP address
     * 
     * @param ipAddress The IP address to set
     */
    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    /**
     * Get the user agent string
     * 
     * @return The user agent string of the client
     */
    public String getUserAgent() {
        return userAgent;
    }

    /**
     * Set the user agent string
     * 
     * @param userAgent The user agent string to set
     */
    public void setUserAgent(String userAgent) {
        this.userAgent = userAgent;
    }

    /**
     * Check if the session is active
     * 
     * @return True if the session is active, false otherwise
     */
    public Boolean isActive() {
        return isActive;
    }

    /**
     * Set whether the session is active
     * 
     * @param isActive The active status to set
     */
    public void setActive(Boolean isActive) {
        this.isActive = isActive;
    }

    /**
     * Invalidate the session
     * 
     * This method marks the session as inactive and updates the last access time.
     */
    public void invalidate() {
        this.isActive = false;
        this.lastAccessTime = LocalDateTime.now();
    }

    /**
     * Update the last access time to the current time
     */
    public void updateLastAccess() {
        this.lastAccessTime = LocalDateTime.now();
    }

    /**
     * Calculate the session duration in seconds
     * 
     * @return The duration in seconds between the start time and last access time
     */
    public long getSessionDuration() {
        // TODO: Implement proper duration calculation considering time zones and DST
        return java.time.Duration.between(startTime, lastAccessTime).getSeconds();
    }

    /**
     * Check if the session has expired based on a timeout period
     * 
     * @param timeoutMinutes The session timeout period in minutes
     * @return True if the session has expired, false otherwise
     */
    public boolean isExpired(int timeoutMinutes) {
        LocalDateTime expirationTime = lastAccessTime.plusMinutes(timeoutMinutes);
        return LocalDateTime.now().isAfter(expirationTime);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        
        UserSession that = (UserSession) o;
        return sessionId != null && sessionId.equals(that.sessionId);
    }
    
    @Override
    public int hashCode() {
        return sessionId != null ? sessionId.hashCode() : 0;
    }
    
    @Override
    public String toString() {
        return "UserSession{" +
                "id=" + id +
                ", user=" + (user != null ? user.getUsername() : "null") +
                ", sessionId='" + sessionId + '\'' +
                ", startTime=" + startTime +
                ", lastAccessTime=" + lastAccessTime +
                ", isActive=" + isActive +
                '}';
    }
}