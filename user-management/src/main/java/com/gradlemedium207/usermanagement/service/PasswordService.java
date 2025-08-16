package com.gradlemedium207.usermanagement.service;

import com.gradlemedium207.usermanagement.model.PasswordResetToken;
import com.gradlemedium207.usermanagement.model.User;
import com.gradlemedium207.usermanagement.repository.PasswordResetTokenRepository;
import com.gradlemedium207.usermanagement.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Service handling password encryption, validation, and reset functionality.
 * This service provides methods for securely handling user passwords, including
 * encryption, validation, and password reset token management.
 */
@Service
public class PasswordService {

    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    // Token expiration time in minutes
    private static final int TOKEN_EXPIRY_MINUTES = 30;

    /**
     * Constructs a new PasswordService with required repositories and encoder
     *
     * @param passwordResetTokenRepository repository for password reset tokens
     * @param userRepository repository for user entities
     * @param passwordEncoder password encoder for encryption
     */
    @Autowired
    public PasswordService(PasswordResetTokenRepository passwordResetTokenRepository,
                          UserRepository userRepository,
                          BCryptPasswordEncoder passwordEncoder) {
        this.passwordResetTokenRepository = passwordResetTokenRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Encrypts a raw password using BCrypt hashing algorithm
     *
     * @param rawPassword the plain text password to encrypt
     * @return the encrypted password hash
     * @throws IllegalArgumentException if the raw password is null or empty
     */
    public String encryptPassword(String rawPassword) {
        if (rawPassword == null || rawPassword.isEmpty()) {
            throw new IllegalArgumentException("Password cannot be null or empty");
        }
        return passwordEncoder.encode(rawPassword);
    }

    /**
     * Validates a raw password against its encrypted version
     *
     * @param rawPassword the plain text password to check
     * @param encryptedPassword the encrypted password hash to validate against
     * @return true if the password matches, false otherwise
     */
    public Boolean validatePassword(String rawPassword, String encryptedPassword) {
        if (rawPassword == null || encryptedPassword == null) {
            return false;
        }
        return passwordEncoder.matches(rawPassword, encryptedPassword);
    }

    /**
     * Generates a password reset token for the specified user
     * Invalidates any existing unused tokens for the user before creating a new one
     *
     * @param userId the ID of the user requesting a password reset
     * @return the generated reset token string, or null if user not found
     */
    @Transactional
    public String generateResetToken(Long userId) {
        User user = userRepository.findOne(userId);
        
        if (user == null) {
            return null;
        }
        
        // Invalidate existing tokens
        List<PasswordResetToken> existingTokens = passwordResetTokenRepository.findByUserIdAndIsUsedFalse(userId);
        existingTokens.forEach(token -> {
            token.markAsUsed();
            passwordResetTokenRepository.save(token);
        });
        
        // Generate new token
        String tokenString = UUID.randomUUID().toString();
        PasswordResetToken token = new PasswordResetToken(tokenString, user, TOKEN_EXPIRY_MINUTES);
        passwordResetTokenRepository.save(token);
        
        return tokenString;
    }

    /**
     * Validates a password reset token
     * A token is valid if it exists, has not been used, and has not expired
     *
     * @param token the token string to validate
     * @return true if the token is valid, false otherwise
     */
    public Boolean validateResetToken(String token) {
        if (token == null || token.isEmpty()) {
            return false;
        }
        
        Optional<PasswordResetToken> tokenOptional = passwordResetTokenRepository.findByToken(token);
        
        if (!tokenOptional.isPresent()) {
            return false;
        }
        
        PasswordResetToken resetToken = tokenOptional.get();
        
        // Check if token is used or expired
        if (resetToken.isUsed() || resetToken.isExpired()) {
            return false;
        }
        
        return true;
    }

    /**
     * Resets a user's password using a valid token
     * If successful, the token is marked as used to prevent reuse
     *
     * @param token the reset token string
     * @param newPassword the new password to set
     * @return true if password was reset successfully, false otherwise
     */
    @Transactional
    public Boolean resetPassword(String token, String newPassword) {
        if (!validateResetToken(token) || newPassword == null || newPassword.isEmpty()) {
            return false;
        }
        
        Optional<PasswordResetToken> tokenOptional = passwordResetTokenRepository.findByToken(token);
        PasswordResetToken resetToken = tokenOptional.get(); // Safe because validateResetToken ensures it exists
        User user = resetToken.getUser();
        
        try {
            // Update password
            user.setPasswordHash(encryptPassword(newPassword));
            userRepository.save(user);
            
            // Mark token as used
            resetToken.markAsUsed();
            passwordResetTokenRepository.save(resetToken);
            
            return true;
        } catch (Exception e) {
            // Log error
            // TODO: Implement proper logging mechanism
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Cleans up expired password reset tokens
     * This method should be scheduled to run periodically
     */
    @Transactional
    public void cleanupExpiredTokens() {
        LocalDateTime now = LocalDateTime.now();
        passwordResetTokenRepository.deleteByExpiresAtBefore(now);
        // TODO: Add logging for maintenance operations
    }
    
    /**
     * Invalidates all unused password reset tokens for a specific user
     * This is useful when a user changes their password directly (not through reset)
     *
     * @param userId the ID of the user
     * @return the number of tokens invalidated
     */
    @Transactional
    public int invalidateUserTokens(Long userId) {
        List<PasswordResetToken> tokens = passwordResetTokenRepository.findByUserIdAndIsUsedFalse(userId);
        
        if (tokens.isEmpty()) {
            return 0;
        }
        
        tokens.forEach(token -> {
            token.markAsUsed();
            passwordResetTokenRepository.save(token);
        });
        
        return tokens.size();
    }
    
    // FIXME: Consider implementing password strength validation
    // TODO: Add methods to enforce password policies (history, complexity, etc.)
}