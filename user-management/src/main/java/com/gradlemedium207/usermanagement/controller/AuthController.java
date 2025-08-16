package com.gradlemedium207.usermanagement.controller;

import com.gradlemedium207.usermanagement.dto.AuthTokenDTO;
import com.gradlemedium207.usermanagement.dto.LoginDTO;
import com.gradlemedium207.usermanagement.dto.UserDTO;
import com.gradlemedium207.usermanagement.model.User;
import com.gradlemedium207.usermanagement.service.AuthenticationService;
import com.gradlemedium207.usermanagement.service.AuthorizationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.Optional;
import java.util.Set;

/**
 * REST controller providing authentication and authorization endpoints.
 * Handles user authentication, token management, and session operations.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    
    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);
    
    private final AuthenticationService authenticationService;
    private final AuthorizationService authorizationService;
    
    /**
     * Constructor for AuthController with required services.
     *
     * @param authenticationService service for authentication operations
     * @param authorizationService service for authorization operations
     */
    @Autowired
    public AuthController(AuthenticationService authenticationService, 
                         AuthorizationService authorizationService) {
        this.authenticationService = authenticationService;
        this.authorizationService = authorizationService;
    }
    
    /**
     * Authenticate user and return tokens.
     * 
     * @param loginDTO login credentials
     * @return response containing authentication tokens if successful
     */
    @PostMapping("/login")
    public ResponseEntity<AuthTokenDTO> login(@Valid @RequestBody LoginDTO loginDTO) {
        logger.debug("Authentication attempt for user: {}", loginDTO.getUsername());
        
        AuthTokenDTO tokenDTO = authenticationService.authenticate(loginDTO);
        
        if (tokenDTO == null) {
            logger.warn("Authentication failed for user: {}", loginDTO.getUsername());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        
        logger.info("User authenticated successfully: {}", loginDTO.getUsername());
        return ResponseEntity.ok(tokenDTO);
    }
    
    /**
     * Refresh authentication token using a refresh token.
     * 
     * @param refreshToken the refresh token
     * @return response containing new authentication tokens if successful
     */
    @PostMapping("/token/refresh")
    public ResponseEntity<AuthTokenDTO> refreshToken(@RequestParam String refreshToken) {
        logger.debug("Token refresh requested");
        
        AuthTokenDTO tokenDTO = authenticationService.refreshToken(refreshToken);
        
        if (tokenDTO == null) {
            logger.warn("Token refresh failed: invalid or expired refresh token");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        
        logger.info("Token refreshed successfully");
        return ResponseEntity.ok(tokenDTO);
    }
    
    /**
     * Logout user and invalidate tokens.
     * 
     * @param request HTTP request containing authentication header
     * @return empty response with appropriate status code
     */
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            logger.debug("Logout requested for token");
            
            try {
                authenticationService.logout(token);
                logger.info("User logged out successfully");
                return ResponseEntity.ok().build();
            } catch (Exception e) {
                logger.error("Error during logout", e);
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
            }
        }
        
        logger.warn("Logout failed: no valid authentication token found");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
    }
    
    /**
     * Validate authentication token.
     * 
     * @param token the token to validate
     * @return true if token is valid, false otherwise
     */
    @GetMapping("/token/validate")
    public ResponseEntity<Boolean> validateToken(@RequestParam String token) {
        logger.debug("Token validation requested");
        
        Boolean isValid = authenticationService.validateToken(token);
        
        if (isValid) {
            logger.debug("Token validated successfully");
        } else {
            logger.warn("Token validation failed: invalid or expired token");
        }
        
        return ResponseEntity.ok(isValid);
    }
    
    /**
     * Get current authenticated user information.
     * 
     * @param request HTTP request containing authentication header
     * @return user information if authentication is valid
     */
    @GetMapping("/user/current")
    public ResponseEntity<UserDTO> getCurrentUser(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            logger.warn("Current user request failed: no valid authentication header");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        
        String token = authHeader.substring(7);
        User user = authenticationService.getCurrentUser(token);
        
        if (user == null) {
            logger.warn("Current user request failed: invalid or expired token");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        
        // Convert User entity to UserDTO
        UserDTO userDTO = convertToDTO(user);
        
        // Add user roles
        Set<String> roles = authenticationService.getUserRoles(token);
        userDTO.setRoles(roles);
        
        logger.debug("Current user information retrieved successfully for user: {}", user.getUsername());
        return ResponseEntity.ok(userDTO);
    }
    
    /**
     * Helper method to convert User entity to UserDTO.
     * 
     * @param user the user entity
     * @return user data transfer object
     */
    private UserDTO convertToDTO(User user) {
        // TODO: Consider moving this to a mapper class for better code organization
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());
        dto.setFirstName(user.getFirstName());
        dto.setLastName(user.getLastName());
        dto.setActive(user.isActive());
        dto.setEmailVerified(user.isEmailVerified());
        dto.setLastLoginDate(user.getLastLoginDate());
        
        // Get roles from user entity
        Set<String> roles = user.getRoles().stream()
                .map(role -> role.getName())
                .collect(java.util.stream.Collectors.toSet());
        dto.setRoles(roles);
        
        return dto;
    }
    
    /**
     * Logout user from all devices.
     * 
     * @param userId the ID of the user to logout from all devices
     * @param request HTTP request containing authentication header for authorization
     * @return empty response with appropriate status code
     */
    @PostMapping("/logout/all")
    public ResponseEntity<Void> logoutAllDevices(@RequestParam Long userId, HttpServletRequest request) {
        // FIXME: Add proper authorization to ensure only admins or the user themselves can perform this action
        String authHeader = request.getHeader("Authorization");
        
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        
        String token = authHeader.substring(7);
        User currentUser = authenticationService.getCurrentUser(token);
        
        if (currentUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        
        // Check if current user is authorized to logout the requested user
        // Allow if it's the same user or if current user has admin role
        boolean isAuthorized = currentUser.getId().equals(userId) ||
                authenticationService.getUserRoles(token).contains("ROLE_ADMIN");
        
        if (!isAuthorized) {
            logger.warn("Unauthorized attempt to logout user {} by user {}", 
                    userId, currentUser.getId());
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        
        try {
            authenticationService.logoutAllDevices(userId);
            logger.info("User {} logged out from all devices successfully", userId);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            logger.error("Error during logout from all devices for user {}", userId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}