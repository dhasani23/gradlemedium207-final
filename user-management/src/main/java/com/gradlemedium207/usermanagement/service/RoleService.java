package com.gradlemedium207.usermanagement.service;

import com.gradlemedium207.usermanagement.dto.RoleDTO;
import com.gradlemedium207.usermanagement.model.Permission;
import com.gradlemedium207.usermanagement.model.Role;
import com.gradlemedium207.usermanagement.repository.PermissionRepository;
import com.gradlemedium207.usermanagement.repository.RoleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityNotFoundException;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Service for managing user roles and role assignments.
 * 
 * This service handles operations related to role management including:
 * - Creating, updating, and deleting roles
 * - Retrieving role information
 * - Managing permissions assigned to roles
 */
@Service
@Transactional
public class RoleService {
    
    private static final Logger logger = LoggerFactory.getLogger(RoleService.class);
    
    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final AuditLogService auditLogService;
    
    /**
     * Constructs a RoleService with required dependencies
     * 
     * @param roleRepository Repository for role entities
     * @param permissionRepository Repository for permission entities
     * @param auditLogService Service for audit logging
     */
    @Autowired
    public RoleService(RoleRepository roleRepository, 
                       PermissionRepository permissionRepository,
                       AuditLogService auditLogService) {
        this.roleRepository = roleRepository;
        this.permissionRepository = permissionRepository;
        this.auditLogService = auditLogService;
    }
    
    /**
     * Create a new role based on the provided DTO
     * 
     * @param roleDTO DTO containing role information
     * @return The created Role entity
     * @throws IllegalArgumentException if role with the same name already exists
     */
    @Transactional
    public Role createRole(RoleDTO roleDTO) {
        logger.debug("Creating new role: {}", roleDTO.getName());
        
        // Validate role name
        if (roleDTO.getName() == null || roleDTO.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Role name cannot be null or empty");
        }
        
        // Check if role already exists
        if (roleRepository.existsByName(roleDTO.getName())) {
            throw new IllegalArgumentException("Role with name " + roleDTO.getName() + " already exists");
        }
        
        // Create new role
        Role role = new Role();
        role.setName(roleDTO.getName());
        role.setDescription(roleDTO.getDescription());
        
        // Add permissions if specified
        if (roleDTO.getPermissions() != null && !roleDTO.getPermissions().isEmpty()) {
            Set<Permission> permissions = processPermissions(roleDTO.getPermissions());
            role.setPermissions(permissions);
        }
        
        Role savedRole = roleRepository.save(role);
        
        // Log role creation
        auditLogService.logSystemEvent("CREATE_ROLE", "ROLE", 
                "Created role: " + role.getName(), true);
        
        return savedRole;
    }
    
    /**
     * Update an existing role
     * 
     * @param roleId ID of the role to update
     * @param roleDTO DTO containing updated role information
     * @return The updated Role entity
     * @throws EntityNotFoundException if role with given ID doesn't exist
     */
    @Transactional
    public Role updateRole(Long roleId, RoleDTO roleDTO) {
        logger.debug("Updating role with ID: {}", roleId);
        
        Role existingRole = roleRepository.findOne(roleId);
        if (existingRole == null) {
            throw new EntityNotFoundException("Role with ID " + roleId + " not found");
        }
        
        // Check for name uniqueness if name is being changed
        if (roleDTO.getName() != null && 
            !roleDTO.getName().equals(existingRole.getName()) &&
            roleRepository.existsByName(roleDTO.getName())) {
            throw new IllegalArgumentException("Role with name " + roleDTO.getName() + " already exists");
        }
        
        // Update properties if provided
        if (roleDTO.getName() != null) {
            existingRole.setName(roleDTO.getName());
        }
        
        if (roleDTO.getDescription() != null) {
            existingRole.setDescription(roleDTO.getDescription());
        }
        
        // Update permissions if provided
        if (roleDTO.getPermissions() != null) {
            Set<Permission> permissions = processPermissions(roleDTO.getPermissions());
            existingRole.setPermissions(permissions);
        }
        
        Role updatedRole = roleRepository.save(existingRole);
        
        // Log role update
        auditLogService.logSystemEvent("UPDATE_ROLE", "ROLE", 
                "Updated role: " + updatedRole.getName(), true);
        
        return updatedRole;
    }
    
    /**
     * Delete a role by ID
     * 
     * @param roleId ID of the role to delete
     * @throws EntityNotFoundException if role with given ID doesn't exist
     */
    @Transactional
    public void deleteRole(Long roleId) {
        logger.debug("Deleting role with ID: {}", roleId);
        
        Role role = roleRepository.findOne(roleId);
        if (role == null) {
            throw new EntityNotFoundException("Role with ID " + roleId + " not found");
        }
        
        // FIXME: Check if role is assigned to any users before deletion
        // This would require injection of UserRepository or a service method
        
        String roleName = role.getName();
        roleRepository.delete(roleId);
        
        // Log role deletion
        auditLogService.logSystemEvent("DELETE_ROLE", "ROLE", 
                "Deleted role: " + roleName, true);
    }
    
    /**
     * Get role by ID
     * 
     * @param roleId ID of the role to retrieve
     * @return The Role entity
     * @throws EntityNotFoundException if role with given ID doesn't exist
     */
    @Transactional(readOnly = true)
    public Role getRoleById(Long roleId) {
        logger.debug("Fetching role with ID: {}", roleId);
        
        Role role = roleRepository.findOne(roleId);
        if (role == null) {
            throw new EntityNotFoundException("Role with ID " + roleId + " not found");
        }
        return role;
    }
    
    /**
     * Get all roles in the system
     * 
     * @return List of all Role entities
     */
    @Transactional(readOnly = true)
    public List<Role> getAllRoles() {
        logger.debug("Fetching all roles");
        return roleRepository.findAll();
    }
    
    /**
     * Assign a permission to a role
     * 
     * @param roleId ID of the role
     * @param permissionId ID of the permission to assign
     * @throws EntityNotFoundException if role or permission doesn't exist
     */
    @Transactional
    public void assignPermissionToRole(Long roleId, Long permissionId) {
        logger.debug("Assigning permission {} to role {}", permissionId, roleId);
        
        Role role = roleRepository.findOne(roleId);
        if (role == null) {
            throw new EntityNotFoundException("Role with ID " + roleId + " not found");
        }
        
        Permission permission = permissionRepository.findOne(permissionId);
        if (permission == null) {
            throw new EntityNotFoundException("Permission with ID " + permissionId + " not found");
        }
        
        // Check if permission is already assigned to the role
        if (role.getPermissions().contains(permission)) {
            logger.info("Permission {} is already assigned to role {}", permissionId, roleId);
            return;
        }
        
        role.addPermission(permission);
        roleRepository.save(role);
        
        // Log permission assignment
        auditLogService.logSystemEvent("ASSIGN_PERMISSION", "ROLE_PERMISSION", 
                "Assigned permission " + permission.getName() + " to role " + role.getName(), true);
    }
    
    /**
     * Remove a permission from a role
     * 
     * @param roleId ID of the role
     * @param permissionId ID of the permission to remove
     * @throws EntityNotFoundException if role or permission doesn't exist
     */
    @Transactional
    public void removePermissionFromRole(Long roleId, Long permissionId) {
        logger.debug("Removing permission {} from role {}", permissionId, roleId);
        
        Role role = roleRepository.findOne(roleId);
        if (role == null) {
            throw new EntityNotFoundException("Role with ID " + roleId + " not found");
        }
        
        Permission permission = permissionRepository.findOne(permissionId);
        if (permission == null) {
            throw new EntityNotFoundException("Permission with ID " + permissionId + " not found");
        }
        
        // Check if the permission is assigned to the role
        if (!role.getPermissions().contains(permission)) {
            logger.info("Permission {} is not assigned to role {}", permissionId, roleId);
            return;
        }
        
        role.removePermission(permission);
        roleRepository.save(role);
        
        // Log permission removal
        auditLogService.logSystemEvent("REMOVE_PERMISSION", "ROLE_PERMISSION", 
                "Removed permission " + permission.getName() + " from role " + role.getName(), true);
    }
    
    /**
     * Convert a RoleDTO to a Role entity
     * 
     * @param roleDTO The DTO to convert
     * @return The converted Role entity
     */
    private Role convertToEntity(RoleDTO roleDTO) {
        Role role = new Role();
        role.setId(roleDTO.getId());
        role.setName(roleDTO.getName());
        role.setDescription(roleDTO.getDescription());
        
        if (roleDTO.getPermissions() != null && !roleDTO.getPermissions().isEmpty()) {
            Set<Permission> permissions = processPermissions(roleDTO.getPermissions());
            role.setPermissions(permissions);
        }
        
        return role;
    }
    
    /**
     * Convert a Role entity to a RoleDTO
     * 
     * @param role The entity to convert
     * @return The converted RoleDTO
     */
    private RoleDTO convertToDTO(Role role) {
        RoleDTO roleDTO = new RoleDTO();
        roleDTO.setId(role.getId());
        roleDTO.setName(role.getName());
        roleDTO.setDescription(role.getDescription());
        
        // Convert permissions to permission names
        Set<String> permissionNames = role.getPermissions().stream()
                .map(Permission::getName)
                .collect(Collectors.toSet());
        roleDTO.setPermissions(permissionNames);
        
        return roleDTO;
    }
    
    /**
     * Process a set of permission names and retrieve the corresponding Permission entities
     * 
     * @param permissionNames Set of permission names to process
     * @return Set of Permission entities
     */
    private Set<Permission> processPermissions(Set<String> permissionNames) {
        Set<Permission> permissions = new HashSet<>();
        
        for (String name : permissionNames) {
            Optional<Permission> permissionOpt = permissionRepository.findByName(name);
            
            if (permissionOpt.isPresent()) {
                permissions.add(permissionOpt.get());
            } else {
                logger.warn("Permission with name {} not found", name);
                // TODO: Consider if we should fail or continue when a permission isn't found
            }
        }
        
        return permissions;
    }
    
    /**
     * Find a role by name
     * 
     * @param name The name of the role to find
     * @return The Role entity if found
     * @throws EntityNotFoundException if no role with the given name exists
     */
    @Transactional(readOnly = true)
    public Role findRoleByName(String name) {
        logger.debug("Finding role by name: {}", name);
        
        return roleRepository.findByName(name)
                .orElseThrow(() -> new EntityNotFoundException("Role with name " + name + " not found"));
    }
    
    // TODO: Add method to get roles by permission
    
    // FIXME: Add validation to ensure system roles cannot be deleted
}