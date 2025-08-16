package com.gradlemedium207.usermanagement.model;

import com.gradlemedium207.common.entity.BaseEntity;

import javax.persistence.*;
import java.util.HashSet;
import java.util.Set;

/**
 * Role entity representing user roles and permissions in the system.
 * This entity defines the various roles that users can have, along with
 * associated permissions that determine access control throughout the application.
 */
@Entity
@Table(name = "roles")
public class Role extends BaseEntity {

    @Column(name = "name", nullable = false, unique = true, length = 50)
    private String name;
    
    @Column(name = "description", length = 255)
    private String description;
    
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "role_permissions",
        joinColumns = @JoinColumn(name = "role_id"),
        inverseJoinColumns = @JoinColumn(name = "permission_id")
    )
    private Set<Permission> permissions = new HashSet<>();
    
    @ManyToMany(mappedBy = "roles")
    private Set<User> users = new HashSet<>();
    
    /**
     * Default constructor
     */
    public Role() {
        // Required by JPA
    }
    
    /**
     * Constructs a new Role with a name
     * 
     * @param name the name of the role
     */
    public Role(String name) {
        this.name = name;
    }
    
    /**
     * Constructs a new Role with a name and description
     * 
     * @param name the name of the role
     * @param description the description of the role
     */
    public Role(String name, String description) {
        this.name = name;
        this.description = description;
    }

    /**
     * Gets the role's ID
     * 
     * @return the role ID
     */
    @Override
    public Long getId() {
        return super.getId();
    }

    /**
     * Sets the role's ID
     * 
     * @param id the ID to set
     */
    @Override
    public void setId(Long id) {
        super.setId(id);
    }

    /**
     * Gets the role name
     * 
     * @return the role name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the role name
     * 
     * @param name the role name to set
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Gets the role description
     * 
     * @return the role description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Sets the role description
     * 
     * @param description the role description to set
     */
    public void setDescription(String description) {
        this.description = description;
    }
    
    /**
     * Gets the set of permissions associated with this role
     * 
     * @return the set of permissions
     */
    public Set<Permission> getPermissions() {
        return permissions;
    }
    
    /**
     * Sets the permissions for this role
     * 
     * @param permissions the set of permissions to set
     */
    public void setPermissions(Set<Permission> permissions) {
        this.permissions = permissions;
    }
    
    /**
     * Adds a permission to this role
     * 
     * @param permission the permission to add
     * @return true if the permission was added successfully
     */
    public boolean addPermission(Permission permission) {
        return this.permissions.add(permission);
    }
    
    /**
     * Removes a permission from this role
     * 
     * @param permission the permission to remove
     * @return true if the permission was removed successfully
     */
    public boolean removePermission(Permission permission) {
        return this.permissions.remove(permission);
    }
    
    /**
     * Gets the set of users assigned to this role
     * 
     * @return the set of users
     */
    public Set<User> getUsers() {
        return users;
    }
    
    /**
     * Sets the users assigned to this role
     * 
     * @param users the set of users to set
     */
    public void setUsers(Set<User> users) {
        this.users = users;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        
        Role role = (Role) o;
        return getId() != null && getId().equals(role.getId());
    }
    
    @Override
    public int hashCode() {
        // Use a constant value for entity with null id
        return getId() == null ? 31 : getId().hashCode();
    }
    
    @Override
    public String toString() {
        return "Role{" +
                "id=" + getId() +
                ", name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", permissionsCount=" + (permissions != null ? permissions.size() : 0) +
                '}';
    }
}