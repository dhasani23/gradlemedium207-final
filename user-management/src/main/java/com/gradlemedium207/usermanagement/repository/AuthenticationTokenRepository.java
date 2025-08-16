package com.gradlemedium207.usermanagement.repository;

import com.gradlemedium207.usermanagement.model.AuthenticationToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for AuthenticationToken entity data access operations.
 * 
 * Provides methods to find, manage and manipulate authentication tokens in the database.
 * Includes custom query methods for token lookup, revocation management and cleanup operations.
 */
@Repository
public interface AuthenticationTokenRepository extends JpaRepository<AuthenticationToken, Long> {
    
    /**
     * Find a token by its token value.
     * This is used during authentication to validate incoming tokens.
     * 
     * @param tokenValue the token value to search for
     * @return Optional containing the token if found, empty otherwise
     */
    Optional<AuthenticationToken> findByTokenValue(String tokenValue);
    
    /**
     * Find all active (non-revoked) tokens for a specific user.
     * Useful for listing user's active sessions or for security auditing.
     * 
     * @param userId the ID of the user
     * @return List of active authentication tokens for the user
     */
    List<AuthenticationToken> findByUserIdAndIsRevokedFalse(Long userId);
    
    /**
     * Delete all tokens that have expired before the specified date and time.
     * This method is typically used by a scheduled cleanup job to remove expired tokens.
     * 
     * @param dateTime the cutoff date time - tokens expired before this will be deleted
     */
    @Modifying
    @Transactional
    @Query("DELETE FROM AuthenticationToken t WHERE t.expiresAt < :dateTime")
    void deleteByExpiresAtBefore(@Param("dateTime") LocalDateTime dateTime);
    
    /**
     * Update revocation status for all tokens belonging to a specific user.
     * This is typically used when a user logs out from all devices or when account security is compromised.
     * 
     * @param userId the ID of the user whose tokens should be updated
     * @param isRevoked the revocation status to set (true to revoke, false to un-revoke)
     */
    @Modifying
    @Transactional
    @Query("UPDATE AuthenticationToken t SET t.isRevoked = :isRevoked WHERE t.user.id = :userId")
    void updateIsRevokedByUserId(@Param("userId") Long userId, @Param("isRevoked") Boolean isRevoked);
    
    /**
     * Find tokens that expire between the specified dates.
     * Useful for monitoring and analytics of token usage.
     * 
     * @param startDate the start date time
     * @param endDate the end date time
     * @return List of tokens that expire within the given date range
     */
    @Query("SELECT t FROM AuthenticationToken t WHERE t.expiresAt BETWEEN :startDate AND :endDate")
    List<AuthenticationToken> findTokensExpiringBetween(
            @Param("startDate") LocalDateTime startDate, 
            @Param("endDate") LocalDateTime endDate);
    
    /**
     * Count active tokens for a specific user.
     * Can be used to enforce limits on concurrent sessions.
     * 
     * @param userId the ID of the user
     * @return number of active tokens
     */
    @Query("SELECT COUNT(t) FROM AuthenticationToken t WHERE t.user.id = :userId AND t.isRevoked = false AND t.expiresAt > CURRENT_TIMESTAMP")
    long countActiveTokensByUserId(@Param("userId") Long userId);
    
    /**
     * Revoke all expired tokens for housekeeping.
     * This can be used instead of deletion to maintain audit history.
     * 
     * @param currentTime the current time - tokens expired before this will be revoked
     * @return number of tokens revoked
     */
    @Modifying
    @Transactional
    @Query("UPDATE AuthenticationToken t SET t.isRevoked = true WHERE t.expiresAt < :currentTime AND t.isRevoked = false")
    int revokeExpiredTokens(@Param("currentTime") LocalDateTime currentTime);

    // TODO: Add method to find tokens by device info when implementing device management features
    
    // FIXME: The updateIsRevokedByUserId method might need optimization for large user bases
}