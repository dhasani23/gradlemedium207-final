package com.gradlemedium207.usermanagement.repository;

import com.gradlemedium207.usermanagement.model.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for UserProfile entity data access operations.
 * Provides methods for retrieving, searching, and validating user profile data.
 *
 * @author GradleMedium207
 * @version 1.0
 */
@Repository
public interface UserProfileRepository extends JpaRepository<UserProfile, Long> {
    
    /**
     * Find a user profile by the associated user's ID.
     * 
     * @param userId the ID of the user
     * @return an Optional containing the UserProfile if found, or empty if not found
     */
    Optional<UserProfile> findByUserId(Long userId);
    
    /**
     * Find a user profile by the associated user's username.
     * This provides a convenient way to look up profiles without knowing the user ID.
     * 
     * @param username the username of the associated user
     * @return an Optional containing the UserProfile if found, or empty if not found
     */
    Optional<UserProfile> findByUserUsername(String username);
    
    /**
     * Check if a user profile exists for a given user ID.
     * This is more efficient than retrieving the entire profile when only existence verification is needed.
     * 
     * @param userId the ID of the user
     * @return true if a profile exists for the user, false otherwise
     */
    Boolean existsByUserId(Long userId);
    
    // TODO: Add method to find profiles by location (city, country) for geographical searches
    
    // FIXME: Consider adding indexing to userId field for performance optimization
}