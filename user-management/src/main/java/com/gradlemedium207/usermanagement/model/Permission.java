package com.gradlemedium207.usermanagement.model;

import com.gradlemedium207.common.entity.BaseEntity;

import javax.persistence.*;
import java.util.HashSet;
import java.util.Set;

/**
 * Permission entity representing specific permissions that can be assigned to roles.
 * This entity defines the various permissions for different resources and actions
 * that are used for fine-grained access control within the application.
 */
@Entity
@Table(name = "permissions", 
       uniqueConstraints = @UniqueConstraint(columnNames = {"resource", "action"}))
public class Permission extends BaseEntity {

    @Column(name = "name", nullable = false, unique = true, length = 100)
    private String name;
    
    @Column(name = "description", length = 255)
    private String description;
    
    @Column(name = "resource", nullable = false, length = 50)
    private String resource;
    
    @Column(name = "action", nullable = false, length = 50)
    private String action;
    
    @ManyToMany(mappedBy = "permissions")
    private Set<Role> roles = new HashSet<>();
    
    /**
     * Default constructor
     */
    public Permission() {
        // Required by JPA
    }
    
    /**
     * Constructs a new Permission with name, resource, and action
     * 
     * @param name the name of the permission
     * @param resource the resource this permission applies to
     * @param action the action this permission allows
     */
    public Permission(String name, String resource, String action) {
        this.name = name;
        this.resource = resource;
        this.action = action;
    }
    
    /**
     * Constructs a new Permission with all fields
     * 
     * @param name the name of the permission
     * @param description the description of the permission
     * @param resource the resource this permission applies to
     * @param action the action this permission allows
     */
    public Permission(String name, String description, String resource, String action) {
        this.name = name;
        this.description = description;
        this.resource = resource;
        this.action = action;
    }

    /**
     * Gets the permission's ID
     * 
     * @return the permission ID
     */
    @Override
    public Long getId() {
        return super.getId();
    }

    /**
     * Sets the permission's ID
     * 
     * @param id the ID to set
     */
    @Override
    public void setId(Long id) {
        super.setId(id);
    }

    /**
     * Gets the permission name
     * 
     * @return the permission name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the permission name
     * 
     * @param name the permission name to set
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Gets the permission description
     * 
     * @return the permission description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Sets the permission description
     * 
     * @param description the permission description to set
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Gets the resource this permission applies to
     * 
     * @return the resource name
     */
    public String getResource() {
        return resource;
    }

    /**
     * Sets the resource this permission applies to
     * 
     * @param resource the resource name to set
     */
    public void setResource(String resource) {
        this.resource = resource;
    }

    /**
     * Gets the action this permission allows
     * 
     * @return the action name
     */
    public String getAction() {
        return action;
    }

    /**
     * Sets the action this permission allows
     * 
     * @param action the action name to set
     */
    public void setAction(String action) {
        this.action = action;
    }

    /**
     * Gets the set of roles that have this permission
     * 
     * @return the set of roles
     */
    public Set<Role> getRoles() {
        return roles;
    }

    /**
     * Sets the roles that have this permission
     * 
     * @param roles the set of roles to set
     */
    public void setRoles(Set<Role> roles) {
        this.roles = roles;
    }
    
    /**
     * Adds a role to this permission
     * 
     * @param role the role to add
     * @return true if the role was added successfully
     */
    public boolean addRole(Role role) {
        return this.roles.add(role);
    }
    
    /**
     * Removes a role from this permission
     * 
     * @param role the role to remove
     * @return true if the role was removed successfully
     */
    public boolean removeRole(Role role) {
        return this.roles.remove(role);
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        
        Permission that = (Permission) o;
        return getId() != null && getId().equals(that.getId());
    }
    
    @Override
    public int hashCode() {
        // Use a constant value for entity with null id
        return getId() == null ? 31 : getId().hashCode();
    }
    
    @Override
    public String toString() {
        return "Permission{" +
                "id=" + getId() +
                ", name='" + name + '\'' +
                ", resource='" + resource + '\'' +
                ", action='" + action + '\'' +
                ", rolesCount=" + (roles != null ? roles.size() : 0) +
                '}';
    }
}