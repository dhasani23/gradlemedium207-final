package com.gradlemedium207.usermanagement.service;

import com.gradlemedium207.usermanagement.dto.UserDTO;
import com.gradlemedium207.usermanagement.model.User;
import com.gradlemedium207.usermanagement.model.UserProfile;
import com.gradlemedium207.usermanagement.repository.UserProfileRepository;
import com.gradlemedium207.usermanagement.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

/**
 * Core service for user management operations including user creation,
 * updates, and profile management.
 */
@Service
public class UserService {

    private final UserRepository userRepository;
    private final UserProfileRepository userProfileRepository;
    private final PasswordService passwordService;
    private final AuditLogService auditLogService;

    /**
     * Constructor for dependency injection.
     *
     * @param userRepository Repository for user entities
     * @param userProfileRepository Repository for user profile entities
     * @param passwordService Service for password operations
     * @param auditLogService Service for audit logging
     */
    @Autowired
    public UserService(
            UserRepository userRepository,
            UserProfileRepository userProfileRepository,
            PasswordService passwordService,
            AuditLogService auditLogService) {
        this.userRepository = userRepository;
        this.userProfileRepository = userProfileRepository;
        this.passwordService = passwordService;
        this.auditLogService = auditLogService;
    }

    /**
     * Gets all users in the system.
     * This method should be protected and only accessible to administrators.
     *
     * @return List of all users
     */
    public List<User> getAllUsers() {
        // In a real implementation, this would include pagination and sorting
        return userRepository.findAll();
    }

    /**
     * Creates a new user in the system.
     *
     * @param userDTO The user data transfer object with user information
     * @return The created user entity
     * @throws IllegalArgumentException If username or email already exists
     */
    @Transactional
    public User createUser(UserDTO userDTO) {
        // Validate username and email uniqueness
        if (userRepository.existsByUsername(userDTO.getUsername())) {
            throw new IllegalArgumentException("Username already exists: " + userDTO.getUsername());
        }
        
        if (userRepository.existsByEmail(userDTO.getEmail())) {
            throw new IllegalArgumentException("Email already exists: " + userDTO.getEmail());
        }
        
        // Create new user
        User user = new User();
        user.setUsername(userDTO.getUsername());
        user.setEmail(userDTO.getEmail());
        user.setFirstName(userDTO.getFirstName());
        user.setLastName(userDTO.getLastName());
        
        // Set default values
        user.setActive(true);
        user.setEmailVerified(false);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        
        // Encrypt and set password
        String encryptedPassword = passwordService.encryptPassword(userDTO.getPassword());
        user.setPasswordHash(encryptedPassword);
        
        // Initialize roles if provided
        if (userDTO.getRoles() != null && !userDTO.getRoles().isEmpty()) {
            user.setRoles(new HashSet<>()); // FIXME: Load actual Role entities based on role names
        } else {
            user.setRoles(new HashSet<>()); // TODO: Assign default roles
        }
        
        // Save user
        User savedUser = userRepository.save(user);
        
        // Create empty profile if needed
        // TODO: Initialize with profile data if available in userDTO
        if (!userProfileRepository.existsByUserId(savedUser.getId())) {
            UserProfile profile = new UserProfile();
            profile.setUser(savedUser);
            profile.setCreatedAt(LocalDateTime.now());
            profile.setUpdatedAt(LocalDateTime.now());
            userProfileRepository.save(profile);
        }
        
        // Log the action
        auditLogService.logUserAction(
            savedUser.getId(),
            "CREATE_USER",
            "User",
            true
        );
        
        return savedUser;
    }

    /**
     * Updates an existing user's information.
     *
     * @param userId The ID of the user to update
     * @param userDTO The user data transfer object with updated information
     * @return The updated user entity
     * @throws IllegalArgumentException If user not found or validation fails
     */
    @Transactional
    public User updateUser(Long userId, UserDTO userDTO) {
        User user = getUserById(userId);
        
        // Check email uniqueness if changed
        if (!user.getEmail().equals(userDTO.getEmail()) &&
                userRepository.existsByEmail(userDTO.getEmail())) {
            throw new IllegalArgumentException("Email already exists: " + userDTO.getEmail());
        }
        
        // Update user fields
        user.setFirstName(userDTO.getFirstName());
        user.setLastName(userDTO.getLastName());
        user.setEmail(userDTO.getEmail());
        user.setUpdatedAt(LocalDateTime.now());
        
        // Update password if provided
        if (userDTO.getPassword() != null && !userDTO.getPassword().isEmpty()) {
            String encryptedPassword = passwordService.encryptPassword(userDTO.getPassword());
            user.setPasswordHash(encryptedPassword);
        }
        
        // TODO: Update roles if needed
        
        User updatedUser = userRepository.save(user);
        
        // Log the action
        auditLogService.logUserAction(
            updatedUser.getId(),
            "UPDATE_USER",
            "User",
            true
        );
        
        return updatedUser;
    }

    /**
     * Retrieves a user by their ID.
     *
     * @param userId The ID of the user to retrieve
     * @return The user entity
     * @throws IllegalArgumentException If user not found
     */
    public User getUserById(Long userId) {
        User user = userRepository.findOne(userId);
        if (user == null) {
            throw new IllegalArgumentException("User not found with ID: " + userId);
        }
        return user;
    }

    /**
     * Retrieves a user by their username.
     *
     * @param username The username of the user to retrieve
     * @return The user entity
     * @throws IllegalArgumentException If user not found
     */
    public User getUserByUsername(String username) {
        return userRepository.findByUsername(username)
            .orElseThrow(() -> new IllegalArgumentException("User not found with username: " + username));
    }

    /**
     * Activates a user account.
     *
     * @param userId The ID of the user to activate
     * @throws IllegalArgumentException If user not found
     */
    @Transactional
    public void activateUser(Long userId) {
        User user = getUserById(userId);
        
        if (user.isActive()) {
            // User is already active, nothing to do
            return;
        }
        
        user.setActive(true);
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);
        
        auditLogService.logUserAction(
            userId,
            "ACTIVATE_USER",
            "User",
            true
        );
    }

    /**
     * Deactivates a user account.
     *
     * @param userId The ID of the user to deactivate
     * @throws IllegalArgumentException If user not found
     */
    @Transactional
    public void deactivateUser(Long userId) {
        User user = getUserById(userId);
        
        if (!user.isActive()) {
            // User is already inactive, nothing to do
            return;
        }
        
        user.setActive(false);
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);
        
        // TODO: Consider invalidating all sessions and tokens for this user
        
        auditLogService.logUserAction(
            userId,
            "DEACTIVATE_USER",
            "User",
            true
        );
    }

    /**
     * Deletes a user account.
     * Note: This might be a soft delete or a hard delete based on business requirements.
     *
     * @param userId The ID of the user to delete
     * @throws IllegalArgumentException If user not found
     */
    @Transactional
    public void deleteUser(Long userId) {
        User user = getUserById(userId);
        
        // Log the action before deletion
        auditLogService.logUserAction(
            userId,
            "DELETE_USER",
            "User",
            true
        );
        
        // FIXME: Consider implementing soft delete instead of hard delete
        // For now, we'll do a hard delete
        
        // Delete associated profile first to avoid constraint violations
        Optional<UserProfile> profile = userProfileRepository.findByUserId(userId);
        profile.ifPresent(userProfileRepository::delete);
        
        // Delete the user
        userRepository.delete(user);
    }
}