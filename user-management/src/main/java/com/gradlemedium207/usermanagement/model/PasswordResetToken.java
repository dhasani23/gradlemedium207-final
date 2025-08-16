package com.gradlemedium207.usermanagement.model;

import com.gradlemedium207.common.entity.BaseEntity;

import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * Entity representing password reset tokens for secure password recovery.
 * This class manages tokens used for the password recovery process,
 * tracking when they were issued, when they expire, and whether they have been used.
 */
@Entity
@Table(name = "password_reset_tokens")
public class PasswordResetToken extends BaseEntity {

    @Column(name = "token", nullable = false, unique = true)
    private String token;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @Column(name = "issued_at", nullable = false)
    private LocalDateTime issuedAt;
    
    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;
    
    @Column(name = "is_used", nullable = false)
    private Boolean isUsed = false;

    /**
     * Default constructor required by JPA
     */
    public PasswordResetToken() {
        // Required by JPA
    }
    
    /**
     * Constructs a new password reset token for a specific user
     * 
     * @param token the token value
     * @param user the user associated with this token
     * @param expiryMinutes the number of minutes until the token expires
     */
    public PasswordResetToken(String token, User user, int expiryMinutes) {
        this.token = token;
        this.user = user;
        this.issuedAt = LocalDateTime.now();
        this.expiresAt = issuedAt.plusMinutes(expiryMinutes);
        this.isUsed = false;
    }

    /**
     * Gets the token's ID
     * 
     * @return the token's ID
     */
    @Override
    public Long getId() {
        return super.getId();
    }

    /**
     * Sets the token's ID
     * 
     * @param id the ID to set
     */
    @Override
    public void setId(Long id) {
        super.setId(id);
    }

    /**
     * Gets the reset token
     * 
     * @return the token string
     */
    public String getToken() {
        return token;
    }

    /**
     * Sets the reset token
     * 
     * @param token the token to set
     */
    public void setToken(String token) {
        this.token = token;
    }

    /**
     * Gets the user associated with this token
     * 
     * @return the user
     */
    public User getUser() {
        return user;
    }

    /**
     * Sets the user associated with this token
     * 
     * @param user the user to set
     */
    public void setUser(User user) {
        this.user = user;
    }

    /**
     * Gets the time when the token was issued
     * 
     * @return the issued time
     */
    public LocalDateTime getIssuedAt() {
        return issuedAt;
    }

    /**
     * Sets the time when the token was issued
     * 
     * @param issuedAt the issued time to set
     */
    public void setIssuedAt(LocalDateTime issuedAt) {
        this.issuedAt = issuedAt;
    }

    /**
     * Gets the time when the token expires
     * 
     * @return the expiry time
     */
    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    /**
     * Sets the time when the token expires
     * 
     * @param expiresAt the expiry time to set
     */
    public void setExpiresAt(LocalDateTime expiresAt) {
        this.expiresAt = expiresAt;
    }

    /**
     * Checks if the token is used
     * 
     * @return true if the token has been used, false otherwise
     */
    public Boolean isUsed() {
        return isUsed;
    }

    /**
     * Sets the used status of the token
     * 
     * @param used the used status to set
     */
    public void setUsed(Boolean used) {
        this.isUsed = used;
    }

    /**
     * Checks if the token is expired
     * 
     * @return true if the current time is after the expiry time, false otherwise
     */
    public Boolean isExpired() {
        return LocalDateTime.now().isAfter(expiresAt);
    }

    /**
     * Marks the token as used
     */
    public void markAsUsed() {
        this.isUsed = true;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        
        PasswordResetToken that = (PasswordResetToken) o;
        return getId() != null && getId().equals(that.getId());
    }
    
    @Override
    public int hashCode() {
        // Use a constant value for entity with null id
        return getId() == null ? 31 : getId().hashCode();
    }
    
    @Override
    public String toString() {
        return "PasswordResetToken{" +
                "id=" + getId() +
                ", token='" + token + '\'' +
                ", user=" + (user != null ? user.getUsername() : "null") +
                ", issuedAt=" + issuedAt +
                ", expiresAt=" + expiresAt +
                ", isUsed=" + isUsed +
                '}';
    }
}