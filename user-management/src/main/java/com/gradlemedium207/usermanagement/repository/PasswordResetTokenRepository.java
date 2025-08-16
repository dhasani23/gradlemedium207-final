package com.gradlemedium207.usermanagement.repository;

import com.gradlemedium207.usermanagement.model.PasswordResetToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for PasswordResetToken entity data access operations.
 * 
 * This repository provides methods to manage password reset tokens, including
 * finding tokens by their value, retrieving unused tokens for a specific user,
 * and cleaning up expired tokens.
 */
@Repository
public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {
    
    /**
     * Finds a password reset token by its token value.
     *
     * @param token the token value to search for
     * @return an Optional containing the PasswordResetToken if found, or empty if not found
     */
    Optional<PasswordResetToken> findByToken(String token);
    
    /**
     * Finds all unused password reset tokens associated with a specific user.
     * 
     * This method can be used to check if a user has any active reset tokens before
     * generating a new one, or to invalidate all existing tokens when a user resets
     * their password successfully.
     *
     * @param userId the ID of the user to find tokens for
     * @return a list of unused PasswordResetToken objects for the specified user
     */
    List<PasswordResetToken> findByUserIdAndIsUsedFalse(Long userId);
    
    /**
     * Deletes all password reset tokens that have expired before the specified date and time.
     * 
     * This method is typically used by a scheduled job to clean up expired tokens
     * from the database periodically.
     *
     * @param dateTime the LocalDateTime threshold; tokens expiring before this time will be deleted
     */
    void deleteByExpiresAtBefore(LocalDateTime dateTime);
    
    // TODO: Add method to find all expired tokens for reporting purposes
    
    // FIXME: Consider optimizing batch delete operations for better performance with large datasets
}