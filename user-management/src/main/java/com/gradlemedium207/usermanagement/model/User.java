package com.gradlemedium207.usermanagement.model;

import com.gradlemedium207.common.entity.BaseEntity;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * Core user entity representing a user in the system with authentication and profile information.
 * This entity stores essential user data including credentials, personal information,
 * account status, and associated roles.
 */
@Entity
@Table(name = "users")
public class User extends BaseEntity {

    @Column(name = "username", nullable = false, unique = true, length = 50)
    private String username;
    
    @Column(name = "email", nullable = false, unique = true)
    private String email;
    
    @Column(name = "password_hash", nullable = false)
    private String passwordHash;
    
    @Column(name = "first_name")
    private String firstName;
    
    @Column(name = "last_name")
    private String lastName;
    
    @Column(name = "active")
    private Boolean active = true;
    
    @Column(name = "email_verified")
    private Boolean emailVerified = false;
    
    @Column(name = "last_login_date")
    private LocalDateTime lastLoginDate;
    
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "user_roles",
        joinColumns = @JoinColumn(name = "user_id"),
        inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    private Set<Role> roles = new HashSet<>();
    
    /**
     * Default constructor
     */
    public User() {
        // Required by JPA
    }
    
    /**
     * Constructs a new User with username and email
     * 
     * @param username the user's unique username
     * @param email the user's email address
     */
    public User(String username, String email) {
        this.username = username;
        this.email = email;
    }

    /**
     * Gets the user's unique username
     * 
     * @return the username
     */
    public String getUsername() {
        return username;
    }

    /**
     * Sets the user's username
     * 
     * @param username the username to set
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * Gets the user's email address
     * 
     * @return the email
     */
    public String getEmail() {
        return email;
    }

    /**
     * Sets the user's email address
     * 
     * @param email the email to set
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * Gets the user's encrypted password hash
     * 
     * @return the password hash
     */
    public String getPasswordHash() {
        return passwordHash;
    }

    /**
     * Sets the user's encrypted password hash
     * 
     * @param passwordHash the password hash to set
     */
    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    /**
     * Gets the user's first name
     * 
     * @return the first name
     */
    public String getFirstName() {
        return firstName;
    }

    /**
     * Sets the user's first name
     * 
     * @param firstName the first name to set
     */
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    /**
     * Gets the user's last name
     * 
     * @return the last name
     */
    public String getLastName() {
        return lastName;
    }

    /**
     * Sets the user's last name
     * 
     * @param lastName the last name to set
     */
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    /**
     * Checks if the user account is active
     * 
     * @return true if the user is active, false otherwise
     */
    public Boolean isActive() {
        return active;
    }

    /**
     * Sets the user's active status
     * 
     * @param active the active status to set
     */
    public void setActive(Boolean active) {
        this.active = active;
    }

    /**
     * Checks if the user's email has been verified
     * 
     * @return true if the email is verified, false otherwise
     */
    public Boolean isEmailVerified() {
        return emailVerified;
    }

    /**
     * Sets the user's email verification status
     * 
     * @param emailVerified the email verification status to set
     */
    public void setEmailVerified(Boolean emailVerified) {
        this.emailVerified = emailVerified;
    }

    /**
     * Gets the timestamp of the user's last login
     * 
     * @return the last login date
     */
    public LocalDateTime getLastLoginDate() {
        return lastLoginDate;
    }

    /**
     * Sets the timestamp of the user's last login
     * 
     * @param lastLoginDate the last login date to set
     */
    public void setLastLoginDate(LocalDateTime lastLoginDate) {
        this.lastLoginDate = lastLoginDate;
    }

    /**
     * Gets the set of roles assigned to the user
     * 
     * @return the set of roles
     */
    public Set<Role> getRoles() {
        return roles;
    }

    /**
     * Sets the roles assigned to the user
     * 
     * @param roles the set of roles to set
     */
    public void setRoles(Set<Role> roles) {
        this.roles = roles;
    }
    
    /**
     * Adds a role to this user
     * 
     * @param role the role to add
     */
    public void addRole(Role role) {
        this.roles.add(role);
    }
    
    /**
     * Removes a role from this user
     * 
     * @param role the role to remove
     * @return true if the role was removed, false otherwise
     */
    public boolean removeRole(Role role) {
        return this.roles.remove(role);
    }

    /**
     * Gets the user's full name by combining first and last name
     * 
     * @return the user's full name
     */
    public String getFullName() {
        StringBuilder sb = new StringBuilder();
        if (firstName != null && !firstName.isEmpty()) {
            sb.append(firstName);
            if (lastName != null && !lastName.isEmpty()) {
                sb.append(" ");
            }
        }
        if (lastName != null && !lastName.isEmpty()) {
            sb.append(lastName);
        }
        return sb.toString();
    }
    
    /**
     * Gets the user's name (alias for getFullName)
     * 
     * @return the user's full name
     */
    public String getName() {
        return getFullName();
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        
        User user = (User) o;
        return getId() != null && getId().equals(user.getId());
    }
    
    @Override
    public int hashCode() {
        // Use a constant value for entity with null id
        return getId() == null ? 31 : getId().hashCode();
    }
    
    @Override
    public String toString() {
        return "User{" +
                "id=" + getId() +
                ", username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", active=" + active +
                ", emailVerified=" + emailVerified +
                '}';
    }
}