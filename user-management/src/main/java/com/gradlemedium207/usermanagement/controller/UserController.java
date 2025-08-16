package com.gradlemedium207.usermanagement.controller;

import com.gradlemedium207.usermanagement.dto.UserDTO;
import com.gradlemedium207.usermanagement.model.User;
import com.gradlemedium207.usermanagement.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * REST controller providing endpoints for user management operations.
 * Handles user creation, updates, retrievals, and account status changes.
 */
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    /**
     * Constructor for dependency injection.
     *
     * @param userService Service for user operations
     */
    @Autowired
    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Create a new user.
     *
     * @param userDTO The user data transfer object with user information
     * @return ResponseEntity with the created user DTO and HTTP status 201 (Created)
     */
    @PostMapping
    public ResponseEntity<UserDTO> createUser(@Valid @RequestBody UserDTO userDTO) {
        try {
            User createdUser = userService.createUser(userDTO);
            UserDTO createdUserDTO = convertToDTO(createdUser);
            return new ResponseEntity<>(createdUserDTO, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            // Log the exception
            // TODO: Add proper logging
            System.err.println("Error creating user: " + e.getMessage());
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            // Log the exception
            // TODO: Add proper logging
            System.err.println("Unexpected error creating user: " + e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Update an existing user.
     *
     * @param userId The ID of the user to update
     * @param userDTO The user data transfer object with updated information
     * @return ResponseEntity with the updated user DTO and HTTP status 200 (OK)
     */
    @PutMapping("/{userId}")
    public ResponseEntity<UserDTO> updateUser(
            @PathVariable Long userId, 
            @Valid @RequestBody UserDTO userDTO) {
        try {
            // Ensure the ID in the path matches the ID in the DTO if present
            if (userDTO.getId() != null && !userDTO.getId().equals(userId)) {
                return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
            }
            
            User updatedUser = userService.updateUser(userId, userDTO);
            UserDTO updatedUserDTO = convertToDTO(updatedUser);
            return new ResponseEntity<>(updatedUserDTO, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            // Log the exception
            // TODO: Add proper logging
            System.err.println("Error updating user: " + e.getMessage());
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            // Log the exception
            // TODO: Add proper logging
            System.err.println("Unexpected error updating user: " + e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Get a user by their ID.
     *
     * @param userId The ID of the user to retrieve
     * @return ResponseEntity with the user DTO and HTTP status 200 (OK)
     */
    @GetMapping("/{userId}")
    public ResponseEntity<UserDTO> getUserById(@PathVariable Long userId) {
        try {
            User user = userService.getUserById(userId);
            UserDTO userDTO = convertToDTO(user);
            return new ResponseEntity<>(userDTO, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            // Log the exception
            // TODO: Add proper logging
            System.err.println("Error retrieving user: " + e.getMessage());
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            // Log the exception
            // TODO: Add proper logging
            System.err.println("Unexpected error retrieving user: " + e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Get all users.
     *
     * @return ResponseEntity with a list of user DTOs and HTTP status 200 (OK)
     */
    @GetMapping
    public ResponseEntity<List<UserDTO>> getAllUsers() {
        try {
            // FIXME: Implement pagination to handle large result sets
            List<User> users = userService.getAllUsers();
            
            List<UserDTO> userDTOs = users.stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());
            
            return new ResponseEntity<>(userDTOs, HttpStatus.OK);
        } catch (Exception e) {
            // Log the exception
            // TODO: Add proper logging
            System.err.println("Error retrieving all users: " + e.getMessage());
            return new ResponseEntity<>(new ArrayList<>(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Activate a user account.
     *
     * @param userId The ID of the user to activate
     * @return ResponseEntity with HTTP status 204 (No Content)
     */
    @PostMapping("/{userId}/activate")
    public ResponseEntity<Void> activateUser(@PathVariable Long userId) {
        try {
            userService.activateUser(userId);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } catch (IllegalArgumentException e) {
            // Log the exception
            // TODO: Add proper logging
            System.err.println("Error activating user: " + e.getMessage());
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            // Log the exception
            // TODO: Add proper logging
            System.err.println("Unexpected error activating user: " + e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Deactivate a user account.
     *
     * @param userId The ID of the user to deactivate
     * @return ResponseEntity with HTTP status 204 (No Content)
     */
    @PostMapping("/{userId}/deactivate")
    public ResponseEntity<Void> deactivateUser(@PathVariable Long userId) {
        try {
            userService.deactivateUser(userId);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } catch (IllegalArgumentException e) {
            // Log the exception
            // TODO: Add proper logging
            System.err.println("Error deactivating user: " + e.getMessage());
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            // Log the exception
            // TODO: Add proper logging
            System.err.println("Unexpected error deactivating user: " + e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Delete a user account.
     *
     * @param userId The ID of the user to delete
     * @return ResponseEntity with HTTP status 204 (No Content)
     */
    @DeleteMapping("/{userId}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long userId) {
        try {
            userService.deleteUser(userId);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } catch (IllegalArgumentException e) {
            // Log the exception
            // TODO: Add proper logging
            System.err.println("Error deleting user: " + e.getMessage());
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            // Log the exception
            // TODO: Add proper logging
            System.err.println("Unexpected error deleting user: " + e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Helper method to convert User entity to UserDTO.
     *
     * @param user The user entity to convert
     * @return The corresponding UserDTO
     */
    private UserDTO convertToDTO(User user) {
        if (user == null) {
            return null;
        }

        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());
        dto.setFirstName(user.getFirstName());
        dto.setLastName(user.getLastName());
        dto.setActive(user.isActive());
        dto.setEmailVerified(user.isEmailVerified());
        dto.setLastLoginDate(user.getLastLoginDate());
        
        // Set roles if available
        if (user.getRoles() != null) {
            // TODO: Extract role names from Role entities
            // This is a placeholder implementation assuming Role has a getName() method
            user.getRoles().forEach(role -> dto.addRole(role.getName()));
        }
        
        return dto;
    }
}