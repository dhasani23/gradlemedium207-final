package com.gradlemedium207.usermanagement.dto;

import com.gradlemedium207.common.BaseDTO;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * Data Transfer Object for user information.
 * Used for transferring user data between layers without exposing internal implementation details.
 */
public class UserDTO extends BaseDTO {
    
    private Long id;
    private String username;
    private String email;
    private String firstName;
    private String lastName;
    private Boolean active;
    private Boolean emailVerified;
    private LocalDateTime lastLoginDate;
    private String password;
    private String confirmPassword;
    private Set<String> roles = new HashSet<>();
    
    /**
     * Default constructor
     */
    public UserDTO() {
        // Default constructor required for serialization/deserialization
    }
    
    /**
     * Get user ID
     * 
     * @return User ID
     */
    public Long getId() {
        return id;
    }
    
    /**
     * Set user ID
     * 
     * @param id User ID
     */
    public void setId(Long id) {
        this.id = id;
    }
    
    /**
     * Get username
     * 
     * @return Username
     */
    public String getUsername() {
        return username;
    }
    
    /**
     * Set username
     * 
     * @param username Username
     */
    public void setUsername(String username) {
        this.username = username;
    }
    
    /**
     * Get email address
     * 
     * @return Email address
     */
    public String getEmail() {
        return email;
    }
    
    /**
     * Set email address
     * 
     * @param email Email address
     */
    public void setEmail(String email) {
        this.email = email;
    }
    
    /**
     * Get first name
     * 
     * @return First name
     */
    public String getFirstName() {
        return firstName;
    }
    
    /**
     * Set first name
     * 
     * @param firstName First name
     */
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }
    
    /**
     * Get last name
     * 
     * @return Last name
     */
    public String getLastName() {
        return lastName;
    }
    
    /**
     * Set last name
     * 
     * @param lastName Last name
     */
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }
    
    /**
     * Get active status
     * 
     * @return True if user is active, false otherwise
     */
    public Boolean getActive() {
        return active;
    }
    
    /**
     * Set active status
     * 
     * @param active True if user is active, false otherwise
     */
    public void setActive(Boolean active) {
        this.active = active;
    }
    
    /**
     * Get email verification status
     * 
     * @return True if email is verified, false otherwise
     */
    public Boolean getEmailVerified() {
        return emailVerified;
    }
    
    /**
     * Set email verification status
     * 
     * @param emailVerified True if email is verified, false otherwise
     */
    public void setEmailVerified(Boolean emailVerified) {
        this.emailVerified = emailVerified;
    }
    
    /**
     * Get last login date
     * 
     * @return Last login timestamp
     */
    /**
     * Get password (only used during registration or password changes)
     * 
     * @return Password
     */
    public String getPassword() {
        return password;
    }
    
    /**
     * Set password
     * 
     * @param password Password
     */
    public void setPassword(String password) {
        this.password = password;
    }
    
    /**
     * Get password confirmation (used to verify password during registration or changes)
     * 
     * @return Password confirmation
     */
    public String getConfirmPassword() {
        return confirmPassword;
    }
    
    /**
     * Set password confirmation
     * 
     * @param confirmPassword Password confirmation
     */
    public void setConfirmPassword(String confirmPassword) {
        this.confirmPassword = confirmPassword;
    }
    public LocalDateTime getLastLoginDate() {
        return lastLoginDate;
    }
    
    /**
     * Set last login date
     * 
     * @param lastLoginDate Last login timestamp
     */
    public void setLastLoginDate(LocalDateTime lastLoginDate) {
        this.lastLoginDate = lastLoginDate;
    }
    
    /**
     * Get set of user roles
     * 
     * @return Set of role names
     */
    public Set<String> getRoles() {
        return roles;
    }
    
    /**
     * Set user roles
     * 
     * @param roles Set of role names
     */
    public void setRoles(Set<String> roles) {
        this.roles = roles;
    }
    
    /**
     * Add a role to the user
     * 
     * @param roleName Role name to add
     * @return true if role was added, false if it already existed
     */
    public boolean addRole(String roleName) {
        return roles.add(roleName);
    }
    
    /**
     * Remove a role from the user
     * 
     * @param roleName Role name to remove
     * @return true if role was removed, false if it didn't exist
     */
    public boolean removeRole(String roleName) {
        return roles.remove(roleName);
    }
    
    /**
     * Check if user has a specific role
     * 
     * @param roleName Role name to check
     * @return true if user has the role, false otherwise
     */
    public boolean hasRole(String roleName) {
        return roles.contains(roleName);
    }
    
    /**
     * Returns full name by combining first and last name
     * 
     * @return Full name string
     */
    public String getFullName() {
        // TODO: Add proper null handling for first name and last name
        return firstName + " " + lastName;
    }
    
    @Override
    public String toString() {
        return "UserDTO{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", active=" + active +
                ", emailVerified=" + emailVerified +
                ", lastLoginDate=" + lastLoginDate +
                ", roles=" + roles +
                '}';
    }
    
    // FIXME: Add equals and hashCode methods based on business key
}