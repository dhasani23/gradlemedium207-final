package com.gradlemedium207.usermanagement.controller;

import com.gradlemedium207.usermanagement.dto.RoleDTO;
import com.gradlemedium207.usermanagement.model.Role;
import com.gradlemedium207.usermanagement.service.RoleService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.persistence.EntityNotFoundException;
import javax.validation.Valid;
import java.util.List;
import java.util.stream.Collectors;

/**
 * REST controller for role management operations.
 * Provides endpoints for creating, updating, retrieving, and deleting roles,
 * as well as managing role permissions.
 */
@RestController
@RequestMapping("/api/roles")
public class RoleController {
    
    private static final Logger logger = LoggerFactory.getLogger(RoleController.class);
    
    private final RoleService roleService;
    
    /**
     * Constructor with dependency injection
     * 
     * @param roleService Service for role operations
     */
    @Autowired
    public RoleController(RoleService roleService) {
        this.roleService = roleService;
    }
    
    /**
     * Create a new role
     * 
     * @param roleDTO Data transfer object containing role information
     * @return ResponseEntity containing the created RoleDTO
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<RoleDTO> createRole(@Valid @RequestBody RoleDTO roleDTO) {
        try {
            logger.info("Creating new role: {}", roleDTO.getName());
            Role createdRole = roleService.createRole(roleDTO);
            RoleDTO createdRoleDTO = convertToDTO(createdRole);
            return new ResponseEntity<>(createdRoleDTO, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            logger.error("Failed to create role: {}", e.getMessage());
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            logger.error("Unexpected error when creating role", e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Update an existing role
     * 
     * @param roleId ID of the role to update
     * @param roleDTO Data transfer object containing updated role information
     * @return ResponseEntity containing the updated RoleDTO
     */
    @PutMapping("/{roleId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<RoleDTO> updateRole(@PathVariable Long roleId, @Valid @RequestBody RoleDTO roleDTO) {
        try {
            logger.info("Updating role with ID: {}", roleId);
            Role updatedRole = roleService.updateRole(roleId, roleDTO);
            RoleDTO updatedRoleDTO = convertToDTO(updatedRole);
            return new ResponseEntity<>(updatedRoleDTO, HttpStatus.OK);
        } catch (EntityNotFoundException e) {
            logger.error("Role not found: {}", e.getMessage());
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        } catch (IllegalArgumentException e) {
            logger.error("Invalid role data: {}", e.getMessage());
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            logger.error("Unexpected error when updating role", e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Get role by ID
     * 
     * @param roleId ID of the role to retrieve
     * @return ResponseEntity containing the RoleDTO
     */
    @GetMapping("/{roleId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER_MANAGER')")
    public ResponseEntity<RoleDTO> getRoleById(@PathVariable Long roleId) {
        try {
            logger.info("Fetching role with ID: {}", roleId);
            Role role = roleService.getRoleById(roleId);
            RoleDTO roleDTO = convertToDTO(role);
            return new ResponseEntity<>(roleDTO, HttpStatus.OK);
        } catch (EntityNotFoundException e) {
            logger.error("Role not found: {}", e.getMessage());
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            logger.error("Unexpected error when retrieving role", e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Get all roles
     * 
     * @return ResponseEntity containing list of RoleDTOs
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'USER_MANAGER')")
    public ResponseEntity<List<RoleDTO>> getAllRoles() {
        try {
            logger.info("Fetching all roles");
            List<Role> roles = roleService.getAllRoles();
            List<RoleDTO> roleDTOs = roles.stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());
            return new ResponseEntity<>(roleDTOs, HttpStatus.OK);
        } catch (Exception e) {
            logger.error("Unexpected error when retrieving roles", e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Delete a role
     * 
     * @param roleId ID of the role to delete
     * @return ResponseEntity with no content
     */
    @DeleteMapping("/{roleId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteRole(@PathVariable Long roleId) {
        try {
            logger.info("Deleting role with ID: {}", roleId);
            roleService.deleteRole(roleId);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } catch (EntityNotFoundException e) {
            logger.error("Role not found: {}", e.getMessage());
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            logger.error("Unexpected error when deleting role", e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Assign a permission to a role
     * 
     * @param roleId ID of the role
     * @param permissionId ID of the permission to assign
     * @return ResponseEntity with no content
     */
    @PostMapping("/{roleId}/permissions/{permissionId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> assignPermissionToRole(@PathVariable Long roleId, @PathVariable Long permissionId) {
        try {
            logger.info("Assigning permission {} to role {}", permissionId, roleId);
            roleService.assignPermissionToRole(roleId, permissionId);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } catch (EntityNotFoundException e) {
            logger.error("Role or permission not found: {}", e.getMessage());
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            logger.error("Unexpected error when assigning permission to role", e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Remove a permission from a role
     * 
     * @param roleId ID of the role
     * @param permissionId ID of the permission to remove
     * @return ResponseEntity with no content
     */
    @DeleteMapping("/{roleId}/permissions/{permissionId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> removePermissionFromRole(@PathVariable Long roleId, @PathVariable Long permissionId) {
        try {
            logger.info("Removing permission {} from role {}", permissionId, roleId);
            roleService.removePermissionFromRole(roleId, permissionId);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } catch (EntityNotFoundException e) {
            logger.error("Role or permission not found: {}", e.getMessage());
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            logger.error("Unexpected error when removing permission from role", e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Convert Role entity to RoleDTO
     * 
     * @param role Role entity to convert
     * @return Converted RoleDTO
     */
    private RoleDTO convertToDTO(Role role) {
        RoleDTO roleDTO = new RoleDTO();
        roleDTO.setId(role.getId());
        roleDTO.setName(role.getName());
        roleDTO.setDescription(role.getDescription());
        
        // Convert permissions to permission names
        role.getPermissions().forEach(permission -> 
            roleDTO.addPermission(permission.getName())
        );
        
        return roleDTO;
    }
    
    // TODO: Add endpoint to get roles by permission name
    
    // TODO: Add bulk operations for role management
    
    // FIXME: Add validation to ensure system roles cannot be deleted
}