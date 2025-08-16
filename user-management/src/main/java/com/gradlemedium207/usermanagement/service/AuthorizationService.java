package com.gradlemedium207.usermanagement.service;

import com.gradlemedium207.usermanagement.model.Permission;
import com.gradlemedium207.usermanagement.model.Role;
import com.gradlemedium207.usermanagement.model.User;
import com.gradlemedium207.usermanagement.repository.PermissionRepository;
import com.gradlemedium207.usermanagement.repository.RoleRepository;
import com.gradlemedium207.usermanagement.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Service managing user authorization and role-based access control.
 * This class provides functionality for checking user permissions,
 * managing user roles, and implementing role-based access control.
 */
@Service
public class AuthorizationService {

    private static final Logger logger = LoggerFactory.getLogger(AuthorizationService.class);
    
    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final UserRepository userRepository;
    
    /**
     * Constructs AuthorizationService with required repositories
     * 
     * @param roleRepository repository for role entities
     * @param permissionRepository repository for permission entities
     * @param userRepository repository for user entities
     */
    @Autowired
    public AuthorizationService(RoleRepository roleRepository, 
                               PermissionRepository permissionRepository, 
                               UserRepository userRepository) {
        this.roleRepository = roleRepository;
        this.permissionRepository = permissionRepository;
        this.userRepository = userRepository;
    }
    
    /**
     * Checks if a user has permission to perform an action on a specific resource
     * 
     * @param userId the ID of the user
     * @param resource the resource being accessed
     * @param action the action being performed on the resource
     * @return true if the user has the required permission, false otherwise
     */
    @Transactional(readOnly = true)
    public Boolean hasPermission(Long userId, String resource, String action) {
        if (userId == null || resource == null || action == null) {
            logger.warn("Cannot check permissions with null values: userId={}, resource={}, action={}", 
                userId, resource, action);
            return false;
        }
        
        // Get all permissions for the user
        Set<Permission> permissions = getUserPermissions(userId);
        
        // Check if any permission matches the resource and action
        return permissions.stream()
                .anyMatch(p -> p.getResource().equals(resource) && p.getAction().equals(action));
    }
    
    /**
     * Checks if a user has a specific role
     * 
     * @param userId the ID of the user
     * @param roleName the name of the role to check
     * @return true if the user has the specified role, false otherwise
     */
    @Transactional(readOnly = true)
    public Boolean hasRole(Long userId, String roleName) {
        if (userId == null || roleName == null) {
            logger.warn("Cannot check role with null values: userId={}, roleName={}", userId, roleName);
            return false;
        }
        
        User user = userRepository.findOne(userId);
        if (user == null) {
            logger.warn("User not found with ID: {}", userId);
            return false;
        }
        
        // Check if any of the user's roles matches the given role name
        return user.getRoles().stream()
                .anyMatch(role -> role.getName().equals(roleName));
    }
    
    /**
     * Gets all permissions for a user based on their assigned roles
     * 
     * @param userId the ID of the user
     * @return set of all permissions the user has
     */
    @Transactional(readOnly = true)
    public Set<Permission> getUserPermissions(Long userId) {
        if (userId == null) {
            logger.warn("Cannot get permissions for null userId");
            return new HashSet<>();
        }
        
        User user = userRepository.findOne(userId);
        if (user == null) {
            logger.warn("User not found with ID: {}", userId);
            return new HashSet<>();
        }
        
        // Collect all permissions from all roles
        Set<Permission> permissions = new HashSet<>();
        for (Role role : user.getRoles()) {
            permissions.addAll(role.getPermissions());
        }
        
        return permissions;
    }
    
    /**
     * Gets all roles assigned to a user
     * 
     * @param userId the ID of the user
     * @return set of all roles assigned to the user
     */
    @Transactional(readOnly = true)
    public Set<Role> getUserRoles(Long userId) {
        if (userId == null) {
            logger.warn("Cannot get roles for null userId");
            return new HashSet<>();
        }
        
        User user = userRepository.findOne(userId);
        if (user == null) {
            logger.warn("User not found with ID: {}", userId);
            return new HashSet<>();
        }
        
        return new HashSet<>(user.getRoles());
    }
    
    /**
     * Assigns a role to a user
     * 
     * @param userId the ID of the user
     * @param roleId the ID of the role to assign
     * @throws IllegalArgumentException if the user or role is not found
     */
    @Transactional
    public void assignRoleToUser(Long userId, Long roleId) {
        if (userId == null || roleId == null) {
            logger.error("Cannot assign role with null values: userId={}, roleId={}", userId, roleId);
            throw new IllegalArgumentException("User ID and Role ID cannot be null");
        }
        
        // Find user
        User user = userRepository.findOne(userId);
        if (user == null) {
            logger.error("User not found with ID: {}", userId);
            throw new IllegalArgumentException("User not found with ID: " + userId);
        }
        
        // Find role
        Role role = roleRepository.findOne(roleId);
        if (role == null) {
            logger.error("Role not found with ID: {}", roleId);
            throw new IllegalArgumentException("Role not found with ID: " + roleId);
        }
        
        // Check if user already has this role
        if (user.getRoles().stream().anyMatch(r -> r.getId().equals(roleId))) {
            logger.info("User {} already has role {}", userId, roleId);
            return;
        }
        
        // Assign role to user
        user.addRole(role);
        userRepository.save(user);
        logger.info("Role {} assigned to user {}", roleId, userId);
    }
    
    /**
     * Removes a role from a user
     * 
     * @param userId the ID of the user
     * @param roleId the ID of the role to remove
     * @throws IllegalArgumentException if the user or role is not found
     */
    @Transactional
    public void removeRoleFromUser(Long userId, Long roleId) {
        if (userId == null || roleId == null) {
            logger.error("Cannot remove role with null values: userId={}, roleId={}", userId, roleId);
            throw new IllegalArgumentException("User ID and Role ID cannot be null");
        }
        
        // Find user
        User user = userRepository.findOne(userId);
        if (user == null) {
            logger.error("User not found with ID: {}", userId);
            throw new IllegalArgumentException("User not found with ID: " + userId);
        }
        
        // Find role
        Role role = roleRepository.findOne(roleId);
        if (role == null) {
            logger.error("Role not found with ID: {}", roleId);
            throw new IllegalArgumentException("Role not found with ID: " + roleId);
        }
        
        // Check if user has this role
        if (user.getRoles().stream().noneMatch(r -> r.getId().equals(roleId))) {
            logger.info("User {} does not have role {}", userId, roleId);
            return;
        }
        
        // Remove role from user
        user.removeRole(role);
        userRepository.save(user);
        logger.info("Role {} removed from user {}", roleId, userId);
    }

    /**
     * Helper method to check if a user has specific permissions (combining resource and action)
     * 
     * @param userId the user ID
     * @param resourceActionPairs array of resource-action pairs (must be even length)
     * @return true if user has ALL the specified permissions
     * @throws IllegalArgumentException if resourceActionPairs has odd length
     */
    @Transactional(readOnly = true)
    public Boolean hasAllPermissions(Long userId, String... resourceActionPairs) {
        // FIXME: Optimize this method to reduce database queries
        if (resourceActionPairs == null || resourceActionPairs.length == 0) {
            return true; // No permissions to check
        }
        
        if (resourceActionPairs.length % 2 != 0) {
            throw new IllegalArgumentException("Resource-action pairs must be even length");
        }
        
        for (int i = 0; i < resourceActionPairs.length; i += 2) {
            String resource = resourceActionPairs[i];
            String action = resourceActionPairs[i + 1];
            
            if (!hasPermission(userId, resource, action)) {
                return false;
            }
        }
        
        return true;
    }
    
    /**
     * Helper method to check if a user has at least one of the specified permissions
     * 
     * @param userId the user ID
     * @param resourceActionPairs array of resource-action pairs (must be even length)
     * @return true if user has ANY of the specified permissions
     * @throws IllegalArgumentException if resourceActionPairs has odd length
     */
    @Transactional(readOnly = true)
    public Boolean hasAnyPermission(Long userId, String... resourceActionPairs) {
        // TODO: Implement caching to improve performance for frequent permission checks
        if (resourceActionPairs == null || resourceActionPairs.length == 0) {
            return false; // No permissions to check
        }
        
        if (resourceActionPairs.length % 2 != 0) {
            throw new IllegalArgumentException("Resource-action pairs must be even length");
        }
        
        for (int i = 0; i < resourceActionPairs.length; i += 2) {
            String resource = resourceActionPairs[i];
            String action = resourceActionPairs[i + 1];
            
            if (hasPermission(userId, resource, action)) {
                return true;
            }
        }
        
        return false;
    }
}