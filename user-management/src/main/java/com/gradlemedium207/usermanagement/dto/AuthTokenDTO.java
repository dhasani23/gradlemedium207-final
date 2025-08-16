package com.gradlemedium207.usermanagement.dto;

import java.io.Serializable;

/**
 * Data transfer object for authentication tokens.
 * Contains JWT access and refresh tokens along with metadata.
 */
public class AuthTokenDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * JWT access token used for API authentication
     */
    private String accessToken;
    
    /**
     * JWT refresh token used to obtain new access tokens
     */
    private String refreshToken;
    
    /**
     * Type of token (typically "Bearer")
     */
    private String tokenType;
    
    /**
     * Token expiration time in seconds
     */
    private Long expiresIn;
    
    /**
     * Token scope defining access permissions
     */
    private String scope;

    /**
     * Default constructor
     */
    public AuthTokenDTO() {
        // Default constructor required for serialization/deserialization
        this.tokenType = "Bearer"; // Default token type
    }

    /**
     * Parameterized constructor
     *
     * @param accessToken JWT access token
     * @param refreshToken JWT refresh token
     * @param expiresIn Token expiration time in seconds
     * @param scope Token scope
     */
    public AuthTokenDTO(String accessToken, String refreshToken, Long expiresIn, String scope) {
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
        this.tokenType = "Bearer"; // Default token type
        this.expiresIn = expiresIn;
        this.scope = scope;
    }

    /**
     * Gets the JWT access token
     *
     * @return The JWT access token
     */
    public String getAccessToken() {
        return accessToken;
    }

    /**
     * Sets the JWT access token
     *
     * @param accessToken The JWT access token
     */
    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }

    /**
     * Gets the JWT refresh token
     *
     * @return The JWT refresh token
     */
    public String getRefreshToken() {
        return refreshToken;
    }

    /**
     * Sets the JWT refresh token
     *
     * @param refreshToken The JWT refresh token
     */
    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }

    /**
     * Gets the token type
     *
     * @return The token type (typically "Bearer")
     */
    public String getTokenType() {
        return tokenType;
    }

    /**
     * Sets the token type
     *
     * @param tokenType The token type
     */
    public void setTokenType(String tokenType) {
        this.tokenType = tokenType;
    }

    /**
     * Gets the token expiration time in seconds
     *
     * @return The token expiration time
     */
    public Long getExpiresIn() {
        return expiresIn;
    }

    /**
     * Sets the token expiration time in seconds
     *
     * @param expiresIn The token expiration time
     */
    public void setExpiresIn(Long expiresIn) {
        this.expiresIn = expiresIn;
    }

    /**
     * Gets the token scope
     *
     * @return The token scope
     */
    public String getScope() {
        return scope;
    }

    /**
     * Sets the token scope
     *
     * @param scope The token scope
     */
    public void setScope(String scope) {
        this.scope = scope;
    }

    @Override
    public String toString() {
        return "AuthTokenDTO{" +
                "accessToken='" + (accessToken != null ? "[PROTECTED]" : null) + '\'' +
                ", refreshToken='" + (refreshToken != null ? "[PROTECTED]" : null) + '\'' +
                ", tokenType='" + tokenType + '\'' +
                ", expiresIn=" + expiresIn +
                ", scope='" + scope + '\'' +
                '}';
    }

    // TODO: Add token validation methods if needed
    
    /**
     * Checks if the access token has expired
     * 
     * @param currentTimeMillis Current time in milliseconds
     * @return true if the token has expired, false otherwise
     */
    public boolean isExpired(long currentTimeMillis) {
        // FIXME: Implement proper token expiration check based on JWT claims
        return false;
    }
}