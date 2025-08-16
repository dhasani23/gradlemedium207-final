package com.gradlemedium207.usermanagement.repository;

import com.gradlemedium207.usermanagement.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for User entity data access operations.
 * This interface provides methods for querying and manipulating user data in the database.
 * It extends JpaRepository to leverage Spring Data JPA functionality for common CRUD operations.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    /**
     * Find a user by their unique username
     *
     * @param username the username to search for
     * @return an Optional containing the user if found, empty otherwise
     */
    Optional<User> findByUsername(String username);
    
    /**
     * Find a user by their email address
     *
     * @param email the email to search for
     * @return an Optional containing the user if found, empty otherwise
     */
    Optional<User> findByEmail(String email);
    
    /**
     * Find a user by either their username or email address
     * This is useful for login functionality where users can login with either username or email
     *
     * @param username the username to search for
     * @param email the email to search for
     * @return an Optional containing the user if found by either field, empty otherwise
     */
    Optional<User> findByUsernameOrEmail(String username, String email);
    
    /**
     * Find all users with active status set to true
     *
     * @return a list of all active users
     */
    List<User> findByActiveTrue();
    
    /**
     * Check if a user with the given username exists
     *
     * @param username the username to check
     * @return true if the username exists, false otherwise
     */
    Boolean existsByUsername(String username);
    
    /**
     * Check if a user with the given email exists
     *
     * @param email the email to check
     * @return true if the email exists, false otherwise
     */
    Boolean existsByEmail(String email);
    
    // TODO: Add method to find users by role when implementing role-based queries
    
    // FIXME: Consider adding pagination support for queries that might return large result sets
}