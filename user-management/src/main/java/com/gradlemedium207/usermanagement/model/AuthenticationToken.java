package com.gradlemedium207.usermanagement.model;

import com.gradlemedium207.common.entity.BaseEntity;

import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * Entity representing JWT authentication tokens for user sessions.
 * 
 * This entity stores information about authentication tokens issued to users
 * for maintaining sessions across requests. It tracks token values, expiration,
 * token types (ACCESS/REFRESH), and device information for security auditing.
 */
@Entity
@Table(name = "authentication_tokens")
public class AuthenticationToken extends BaseEntity {

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @Column(name = "token_value", nullable = false, length = 512)
    private String tokenValue;
    
    @Column(name = "token_type", nullable = false)
    private String tokenType;
    
    @Column(name = "issued_at", nullable = false)
    private LocalDateTime issuedAt;
    
    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;
    
    @Column(name = "is_revoked", nullable = false)
    private Boolean isRevoked = false;
    
    @Column(name = "device_info", length = 255)
    private String deviceInfo;
    
    /**
     * Default constructor required by JPA.
     */
    public AuthenticationToken() {
        // Required by JPA
    }
    
    /**
     * Constructs a new authentication token with essential information.
     *
     * @param user the associated user
     * @param tokenValue the JWT token value
     * @param tokenType the type of token (ACCESS, REFRESH)
     * @param expiresAt when the token expires
     */
    public AuthenticationToken(User user, String tokenValue, String tokenType, LocalDateTime expiresAt) {
        this.user = user;
        this.tokenValue = tokenValue;
        this.tokenType = tokenType;
        this.issuedAt = LocalDateTime.now();
        this.expiresAt = expiresAt;
        this.isRevoked = false;
    }
    
    /**
     * Gets the token's ID.
     *
     * @return the token ID
     */
    @Override
    public Long getId() {
        return super.getId();
    }
    
    /**
     * Sets the token's ID.
     *
     * @param id the token ID to set
     */
    @Override
    public void setId(Long id) {
        super.setId(id);
    }
    
    /**
     * Gets the associated user.
     *
     * @return the user
     */
    public User getUser() {
        return user;
    }
    
    /**
     * Sets the associated user.
     *
     * @param user the user to set
     */
    public void setUser(User user) {
        this.user = user;
    }
    
    /**
     * Gets the token value.
     *
     * @return the token value
     */
    public String getTokenValue() {
        return tokenValue;
    }
    
    /**
     * Sets the token value.
     *
     * @param tokenValue the token value to set
     */
    public void setTokenValue(String tokenValue) {
        this.tokenValue = tokenValue;
    }
    
    /**
     * Gets the token type.
     *
     * @return the token type
     */
    public String getTokenType() {
        return tokenType;
    }
    
    /**
     * Sets the token type.
     *
     * @param tokenType the token type to set
     */
    public void setTokenType(String tokenType) {
        this.tokenType = tokenType;
    }
    
    /**
     * Gets the issued at timestamp.
     *
     * @return the issued at timestamp
     */
    public LocalDateTime getIssuedAt() {
        return issuedAt;
    }
    
    /**
     * Sets the issued at timestamp.
     *
     * @param issuedAt the issued at timestamp to set
     */
    public void setIssuedAt(LocalDateTime issuedAt) {
        this.issuedAt = issuedAt;
    }
    
    /**
     * Gets the expires at timestamp.
     *
     * @return the expires at timestamp
     */
    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }
    
    /**
     * Sets the expires at timestamp.
     *
     * @param expiresAt the expires at timestamp to set
     */
    public void setExpiresAt(LocalDateTime expiresAt) {
        this.expiresAt = expiresAt;
    }
    
    /**
     * Checks if the token is revoked.
     *
     * @return true if the token is revoked, false otherwise
     */
    public Boolean isRevoked() {
        return isRevoked;
    }
    
    /**
     * Sets whether the token is revoked.
     *
     * @param isRevoked the revoked status to set
     */
    public void setRevoked(Boolean isRevoked) {
        this.isRevoked = isRevoked;
    }
    
    /**
     * Gets the device information.
     *
     * @return the device information
     */
    public String getDeviceInfo() {
        return deviceInfo;
    }
    
    /**
     * Sets the device information.
     *
     * @param deviceInfo the device information to set
     */
    public void setDeviceInfo(String deviceInfo) {
        this.deviceInfo = deviceInfo;
    }
    
    /**
     * Checks if the token is expired based on the current time.
     *
     * @return true if the token has expired, false otherwise
     */
    public Boolean isExpired() {
        return LocalDateTime.now().isAfter(expiresAt);
    }
    
    /**
     * Convenience method to check if a token is valid.
     * A token is valid if it's not expired and not revoked.
     *
     * @return true if the token is valid, false otherwise
     */
    public Boolean isValid() {
        return !isExpired() && !isRevoked;
    }
    
    /**
     * Revokes this token.
     * This is a convenience method to revoke a token, which sets isRevoked to true.
     */
    public void revoke() {
        this.isRevoked = true;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        
        AuthenticationToken token = (AuthenticationToken) o;
        return getId() != null && getId().equals(token.getId());
    }
    
    @Override
    public int hashCode() {
        // Use a constant value for entity with null id
        return getId() == null ? 31 : getId().hashCode();
    }
    
    @Override
    public String toString() {
        return "AuthenticationToken{" +
                "id=" + getId() +
                ", user=" + (user != null ? user.getUsername() : "null") +
                ", tokenType='" + tokenType + '\'' +
                ", issuedAt=" + issuedAt +
                ", expiresAt=" + expiresAt +
                ", isRevoked=" + isRevoked +
                '}';
    }
}