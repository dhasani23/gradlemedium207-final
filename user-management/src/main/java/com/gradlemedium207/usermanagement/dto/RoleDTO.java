package com.gradlemedium207.usermanagement.dto;

import com.gradlemedium207.common.BaseDTO;

import java.util.HashSet;
import java.util.Set;

/**
 * Data Transfer Object for role information.
 * This class represents the role data to be transferred between different layers of the application.
 * Extends BaseDTO to inherit common DTO functionality.
 */
public class RoleDTO extends BaseDTO {

    private static final long serialVersionUID = 1L;
    
    private Long id;
    private String name;
    private String description;
    private Set<String> permissions;
    
    /**
     * Default constructor
     */
    public RoleDTO() {
        this.permissions = new HashSet<>();
    }
    
    /**
     * Constructor with role name
     * 
     * @param name The role name
     */
    public RoleDTO(String name) {
        this();
        this.name = name;
    }
    
    /**
     * Constructor with role name and description
     * 
     * @param name The role name
     * @param description The role description
     */
    public RoleDTO(String name, String description) {
        this(name);
        this.description = description;
    }

    /**
     * Get role ID
     * 
     * @return The role ID
     */
    public Long getId() {
        return id;
    }

    /**
     * Set role ID
     * 
     * @param id The role ID
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Get role name
     * 
     * @return The role name
     */
    public String getName() {
        return name;
    }

    /**
     * Set role name
     * 
     * @param name The role name
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Get role description
     * 
     * @return The role description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Set role description
     * 
     * @param description The role description
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Get permissions associated with this role
     * 
     * @return Set of permission names
     */
    public Set<String> getPermissions() {
        return permissions;
    }

    /**
     * Set permissions for this role
     * 
     * @param permissions Set of permission names
     */
    public void setPermissions(Set<String> permissions) {
        this.permissions = permissions;
    }
    
    /**
     * Add a single permission to this role
     * 
     * @param permission The permission name to add
     * @return true if the permission was added, false if it was already present
     */
    public boolean addPermission(String permission) {
        return this.permissions.add(permission);
    }
    
    /**
     * Remove a permission from this role
     * 
     * @param permission The permission name to remove
     * @return true if the permission was removed, false if it wasn't present
     */
    public boolean removePermission(String permission) {
        return this.permissions.remove(permission);
    }
    
    /**
     * Check if the role has a specific permission
     * 
     * @param permission The permission name to check
     * @return true if the role has the permission, false otherwise
     */
    public boolean hasPermission(String permission) {
        return this.permissions.contains(permission);
    }

    @Override
    public String toString() {
        return "RoleDTO{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", permissions=" + permissions +
                '}';
    }
    
    // FIXME: Implement proper equals and hashCode methods
}