package com.gradlemedium207.usermanagement.service;

import com.gradlemedium207.usermanagement.model.AuthenticationToken;
import com.gradlemedium207.usermanagement.model.User;
import com.gradlemedium207.usermanagement.repository.AuthenticationTokenRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
// Import core JWT exceptions
import io.jsonwebtoken.SignatureException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for JWT token generation, validation, and management.
 * 
 * This service handles JWT token operations including generation, validation,
 * information extraction, revocation, and cleanup of expired tokens.
 */
@Service
public class JwtTokenService {

    private final AuthenticationTokenRepository authenticationTokenRepository;
    
    @Value("${jwt.secret:defaultSecretKeyThatShouldBeOverriddenInProduction}")
    private String jwtSecret;
    
    @Value("${jwt.expiration:86400000}") // Default to 24 hours
    private Long jwtExpirationMs;

    /**
     * Constructor for JwtTokenService.
     *
     * @param authenticationTokenRepository repository for authentication tokens
     */
    @Autowired
    public JwtTokenService(AuthenticationTokenRepository authenticationTokenRepository) {
        this.authenticationTokenRepository = authenticationTokenRepository;
    }
    
    /**
     * Post-construct validation to ensure JWT secret is set properly.
     * Logs a warning if the default secret is used in production.
     */
    @PostConstruct
    public void init() {
        if ("defaultSecretKeyThatShouldBeOverriddenInProduction".equals(jwtSecret)) {
            // Log a warning if the default secret is being used
            System.out.println("WARNING: Default JWT secret is being used. This is insecure for production environments!");
            // In a real app, use a proper logger: log.warn("Default JWT secret is being used...")
        }
    }

    /**
     * Generates a JWT token for a user with specified roles.
     * 
     * @param username the username for which to generate the token
     * @param roles the set of roles associated with the user
     * @return the generated JWT token string
     */
    public String generateToken(String username, Set<String> roles) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtExpirationMs);
        
        // Build claims (payload)
        Map<String, Object> claims = new HashMap<>();
        claims.put("roles", String.join(",", roles)); // Store roles as comma-separated string
        
        // Generate the token
        String token = Jwts.builder()
                .setClaims(claims)
                .setSubject(username)
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(SignatureAlgorithm.HS512, jwtSecret)
                .compact();
        
        // TODO: Consider storing a reference to this token in the database for revocation capabilities
        
        return token;
    }
    
    /**
     * Stores a generated token in the database for tracking and revocation.
     * 
     * @param user the user to whom the token belongs
     * @param tokenValue the JWT token string
     * @param deviceInfo optional device information for security tracking
     * @return the created AuthenticationToken entity
     */
    public AuthenticationToken storeToken(User user, String tokenValue, String deviceInfo) {
        // Extract expiration date from token
        Date expirationDate = extractClaims(tokenValue).getExpiration();
        LocalDateTime expiresAt = expirationDate.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime();
        
        // Create and save token entity
        AuthenticationToken token = new AuthenticationToken(
                user, 
                tokenValue, 
                "ACCESS", // Default token type
                expiresAt
        );
        
        if (deviceInfo != null) {
            token.setDeviceInfo(deviceInfo);
        }
        
        return authenticationTokenRepository.save(token);
    }

    /**
     * Validates a JWT token.
     * 
     * @param token the JWT token string to validate
     * @return true if the token is valid, false otherwise
     */
    public Boolean validateToken(String token) {
        try {
            // Parse and verify token signature
            Jwts.parser().setSigningKey(jwtSecret).parseClaimsJws(token);
            
            // Check if token has been revoked in database
            Optional<AuthenticationToken> storedToken = authenticationTokenRepository.findByTokenValue(token);
            if (storedToken.isPresent()) {
                return !storedToken.get().isRevoked() && !storedToken.get().isExpired();
            }
            
            // If token not in database, just check JWT expiration
            return !isTokenExpired(token);
        } catch (SignatureException e) {
            System.out.println("Invalid JWT signature: " + e.getMessage());
            // In a real app, use a proper logger: log.error("Invalid JWT signature: {}", e.getMessage())
            return false;
        } catch (ExpiredJwtException e) {
            System.out.println("JWT token is expired: " + e.getMessage());
            return false;
        } catch (Exception e) {
            System.out.println("Error validating JWT token: " + e.getMessage());
            return false;
        }
    }

    /**
     * Extracts username from JWT token.
     * 
     * @param token the JWT token string
     * @return the username extracted from the token
     */
    public String getUsernameFromToken(String token) {
        try {
            return extractClaims(token).getSubject();
        } catch (Exception e) {
            System.out.println("Error extracting username from token: " + e.getMessage());
            // FIXME: Better exception handling needed here
            return null;
        }
    }

    /**
     * Extracts roles from JWT token.
     * 
     * @param token the JWT token string
     * @return set of roles extracted from the token
     */
    public Set<String> getRolesFromToken(String token) {
        try {
            Claims claims = extractClaims(token);
            String rolesString = claims.get("roles", String.class);
            
            if (rolesString == null || rolesString.isEmpty()) {
                return new HashSet<>();
            }
            
            return Arrays.stream(rolesString.split(","))
                    .collect(Collectors.toSet());
        } catch (Exception e) {
            System.out.println("Error extracting roles from token: " + e.getMessage());
            return new HashSet<>();
        }
    }

    /**
     * Revokes a JWT token.
     * 
     * @param token the JWT token string to revoke
     */
    public void revokeToken(String token) {
        Optional<AuthenticationToken> tokenEntity = authenticationTokenRepository.findByTokenValue(token);
        tokenEntity.ifPresent(authToken -> {
            authToken.revoke();
            authenticationTokenRepository.save(authToken);
        });
    }
    
    /**
     * Revokes all tokens for a specific user.
     * Useful for forced logout on all devices or account compromise situations.
     * 
     * @param userId the ID of the user whose tokens should be revoked
     */
    public void revokeAllUserTokens(Long userId) {
        authenticationTokenRepository.updateIsRevokedByUserId(userId, true);
    }

    /**
     * Cleans up expired tokens from database.
     * This method is scheduled to run periodically.
     */
    @Scheduled(cron = "0 0 2 * * ?") // Run at 2 AM every day
    public void cleanupExpiredTokens() {
        LocalDateTime now = LocalDateTime.now();
        int tokensRevoked = authenticationTokenRepository.revokeExpiredTokens(now);
        
        // If we want to delete instead of just revoking
        // authenticationTokenRepository.deleteByExpiresAtBefore(now);
        
        System.out.println("Cleaned up " + tokensRevoked + " expired tokens");
    }
    
    /**
     * Extracts all claims from a JWT token.
     * 
     * @param token the JWT token string
     * @return the Claims object containing all claims from the token
     */
    private Claims extractClaims(String token) {
        return Jwts.parser()
                .setSigningKey(jwtSecret)
                .parseClaimsJws(token)
                .getBody();
    }
    
    /**
     * Checks if a JWT token is expired.
     * 
     * @param token the JWT token string
     * @return true if expired, false otherwise
     */
    private Boolean isTokenExpired(String token) {
        try {
            final Date expiration = extractClaims(token).getExpiration();
            return expiration.before(new Date());
        } catch (ExpiredJwtException e) {
            return true;
        }
    }
    
    /**
     * Gets JWT secret key (for testing purposes).
     * 
     * @return the JWT secret key
     */
    protected String getJwtSecret() {
        return jwtSecret;
    }
    
    /**
     * Gets JWT expiration time in milliseconds.
     * 
     * @return the JWT expiration time
     */
    public Long getJwtExpirationMs() {
        return jwtExpirationMs;
    }
}