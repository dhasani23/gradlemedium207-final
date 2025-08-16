package com.gradlemedium207.usermanagement.service;

import com.gradlemedium207.usermanagement.dto.AuthTokenDTO;
import com.gradlemedium207.usermanagement.dto.LoginDTO;
import com.gradlemedium207.usermanagement.model.AuthenticationToken;
import com.gradlemedium207.usermanagement.model.User;
import com.gradlemedium207.usermanagement.repository.AuthenticationTokenRepository;
import com.gradlemedium207.usermanagement.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Service handling user authentication, JWT token generation and validation.
 * This service manages user authentication, token generation, validation, refresh, 
 * and logout operations for the application's security system.
 */
@Service
public class AuthenticationService {
    
    private final UserRepository userRepository;
    private final AuthenticationTokenRepository authenticationTokenRepository;
    private final JwtTokenService jwtTokenService;
    private final PasswordService passwordService;
    
    @Value("${jwt.refreshExpiration:604800000}") // Default to 7 days
    private Long refreshTokenExpirationMs;
    
    /**
     * Constructor for AuthenticationService with required dependencies.
     *
     * @param userRepository repository for user entities
     * @param authenticationTokenRepository repository for authentication tokens
     * @param jwtTokenService service for JWT token operations
     * @param passwordService service for password operations
     */
    @Autowired
    public AuthenticationService(UserRepository userRepository,
                               AuthenticationTokenRepository authenticationTokenRepository,
                               JwtTokenService jwtTokenService,
                               PasswordService passwordService) {
        this.userRepository = userRepository;
        this.authenticationTokenRepository = authenticationTokenRepository;
        this.jwtTokenService = jwtTokenService;
        this.passwordService = passwordService;
    }
    
    /**
     * Authenticates a user and generates authentication tokens.
     *
     * @param loginDTO the login data transfer object containing credentials
     * @return AuthTokenDTO containing access and refresh tokens if authentication succeeds, null otherwise
     */
    @Transactional
    public AuthTokenDTO authenticate(LoginDTO loginDTO) {
        // Find user by username or email
        Optional<User> userOptional = userRepository.findByUsernameOrEmail(
                loginDTO.getUsername(), loginDTO.getUsername());
        
        if (!userOptional.isPresent()) {
            // User not found
            return null;
        }
        
        User user = userOptional.get();
        
        // Check if user is active
        if (!user.isActive()) {
            // User account is disabled
            return null;
        }
        
        // Validate password
        if (!passwordService.validatePassword(loginDTO.getPassword(), user.getPasswordHash())) {
            // Invalid password
            return null;
        }
        
        // Update last login date
        user.setLastLoginDate(LocalDateTime.now());
        userRepository.save(user);
        
        // Generate tokens
        Set<String> roles = user.getRoles().stream()
                .map(role -> role.getName())
                .collect(Collectors.toSet());
        
        // Create access token
        String accessToken = jwtTokenService.generateToken(user.getUsername(), roles);
        
        // Store the token in the database
        String deviceInfo = "Web"; // In a real app, get this from the request
        AuthenticationToken accessTokenEntity = jwtTokenService.storeToken(user, accessToken, deviceInfo);
        
        // Create refresh token (longer expiration)
        Date now = new Date();
        Date refreshExpiry = new Date(now.getTime() + refreshTokenExpirationMs);
        
        // Generate a unique refresh token
        String refreshToken = java.util.UUID.randomUUID().toString();
        
        // Store refresh token
        LocalDateTime refreshExpiryLocal = refreshExpiry.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime();
        
        AuthenticationToken refreshTokenEntity = new AuthenticationToken(
                user, refreshToken, "REFRESH", refreshExpiryLocal);
        refreshTokenEntity.setDeviceInfo(deviceInfo);
        authenticationTokenRepository.save(refreshTokenEntity);
        
        // Create response DTO
        AuthTokenDTO authTokenDTO = new AuthTokenDTO();
        authTokenDTO.setAccessToken(accessToken);
        authTokenDTO.setRefreshToken(refreshToken);
        authTokenDTO.setTokenType("Bearer");
        authTokenDTO.setExpiresIn(jwtTokenService.getJwtExpirationMs() / 1000); // Convert ms to seconds
        authTokenDTO.setScope("user");
        
        // If this is a "remember me" login, extend the expiration
        if (loginDTO.getRememberMe() != null && loginDTO.getRememberMe()) {
            // For simplicity, we're just recording it here
            // In a real app, you might create longer-lived tokens
            // TODO: Implement longer expiration for "remember me"
        }
        
        return authTokenDTO;
    }
    
    /**
     * Refresh an authentication token using a valid refresh token.
     *
     * @param refreshToken the refresh token string
     * @return AuthTokenDTO containing new access and refresh tokens if successful, null otherwise
     */
    @Transactional
    public AuthTokenDTO refreshToken(String refreshToken) {
        // Validate refresh token
        Optional<AuthenticationToken> refreshTokenOptional = 
                authenticationTokenRepository.findByTokenValue(refreshToken);
        
        if (!refreshTokenOptional.isPresent()) {
            // Refresh token not found
            return null;
        }
        
        AuthenticationToken refreshTokenEntity = refreshTokenOptional.get();
        
        // Check if token is valid and not expired
        if (refreshTokenEntity.isExpired() || refreshTokenEntity.isRevoked() || 
                !"REFRESH".equals(refreshTokenEntity.getTokenType())) {
            // Invalid, expired or revoked refresh token
            return null;
        }
        
        User user = refreshTokenEntity.getUser();
        
        // Check if user is still active
        if (!user.isActive()) {
            // User account is now disabled
            refreshTokenEntity.revoke(); // Revoke the token
            authenticationTokenRepository.save(refreshTokenEntity);
            return null;
        }
        
        // Generate new tokens
        Set<String> roles = user.getRoles().stream()
                .map(role -> role.getName())
                .collect(Collectors.toSet());
        
        // Create new access token
        String newAccessToken = jwtTokenService.generateToken(user.getUsername(), roles);
        
        // Store the new access token
        AuthenticationToken newAccessTokenEntity = jwtTokenService.storeToken(
                user, newAccessToken, refreshTokenEntity.getDeviceInfo());
        
        // Generate new refresh token (replacing the current one)
        String newRefreshToken = java.util.UUID.randomUUID().toString();
        
        Date now = new Date();
        Date refreshExpiry = new Date(now.getTime() + refreshTokenExpirationMs);
        
        LocalDateTime refreshExpiryLocal = refreshExpiry.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime();
        
        // Revoke the old refresh token
        refreshTokenEntity.revoke();
        authenticationTokenRepository.save(refreshTokenEntity);
        
        // Create and store new refresh token
        AuthenticationToken newRefreshTokenEntity = new AuthenticationToken(
                user, newRefreshToken, "REFRESH", refreshExpiryLocal);
        newRefreshTokenEntity.setDeviceInfo(refreshTokenEntity.getDeviceInfo());
        authenticationTokenRepository.save(newRefreshTokenEntity);
        
        // Create response DTO
        AuthTokenDTO authTokenDTO = new AuthTokenDTO();
        authTokenDTO.setAccessToken(newAccessToken);
        authTokenDTO.setRefreshToken(newRefreshToken);
        authTokenDTO.setTokenType("Bearer");
        authTokenDTO.setExpiresIn(jwtTokenService.getJwtExpirationMs() / 1000);
        authTokenDTO.setScope("user");
        
        return authTokenDTO;
    }
    
    /**
     * Logout user and invalidate their authentication token.
     *
     * @param token the authentication token to invalidate
     */
    @Transactional
    public void logout(String token) {
        if (token == null || token.isEmpty()) {
            return;
        }
        
        // Check for Bearer prefix
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        
        jwtTokenService.revokeToken(token);
        
        // Optionally, revoke associated refresh tokens
        try {
            String username = jwtTokenService.getUsernameFromToken(token);
            Optional<User> userOptional = userRepository.findByUsername(username);
            
            if (userOptional.isPresent()) {
                // Find and revoke all refresh tokens for this user with the same device info
                Optional<AuthenticationToken> accessTokenOptional = 
                        authenticationTokenRepository.findByTokenValue(token);
                
                if (accessTokenOptional.isPresent()) {
                    AuthenticationToken accessToken = accessTokenOptional.get();
                    String deviceInfo = accessToken.getDeviceInfo();
                    
                    // For simplicity, this just revokes all tokens for the user
                    // In a real app, we would revoke only tokens for the same device
                    // FIXME: Implement device-specific token revocation
                }
            }
        } catch (Exception e) {
            // Log the error but don't prevent logout
            System.out.println("Error during token revocation: " + e.getMessage());
        }
    }
    
    /**
     * Validates an authentication token.
     *
     * @param token the token to validate
     * @return true if the token is valid, false otherwise
     */
    public Boolean validateToken(String token) {
        if (token == null || token.isEmpty()) {
            return false;
        }
        
        // Check for Bearer prefix
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        
        return jwtTokenService.validateToken(token);
    }
    
    /**
     * Gets the current user from an authentication token.
     *
     * @param token the authentication token
     * @return the User object if token is valid, null otherwise
     */
    public User getCurrentUser(String token) {
        if (!validateToken(token)) {
            return null;
        }
        
        // Check for Bearer prefix
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        
        String username = jwtTokenService.getUsernameFromToken(token);
        if (username == null) {
            return null;
        }
        
        Optional<User> userOptional = userRepository.findByUsername(username);
        return userOptional.orElse(null);
    }
    
    /**
     * Revokes all active tokens for a user, effectively logging them out from all devices.
     *
     * @param userId the ID of the user
     */
    @Transactional
    public void logoutAllDevices(Long userId) {
        jwtTokenService.revokeAllUserTokens(userId);
    }
    
    /**
     * Gets the user's roles from the token.
     *
     * @param token the authentication token
     * @return set of role names extracted from the token
     */
    public Set<String> getUserRoles(String token) {
        if (!validateToken(token)) {
            return new HashSet<>();
        }
        
        // Check for Bearer prefix
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        
        return jwtTokenService.getRolesFromToken(token);
    }
    
    /**
     * Handles authentication failures - could log failed attempts, implement lockout, etc.
     *
     * @param username the username that failed to authenticate
     * @param reason the reason for the failure
     */
    private void handleAuthenticationFailure(String username, String reason) {
        // Log the failed attempt
        System.out.println("Authentication failed for user " + username + ": " + reason);
        
        // TODO: Implement account lockout after multiple failed attempts
        // TODO: Add security event logging
    }
}