package com.gradlemedium207.usermanagement.dto;

/**
 * Data transfer object for user login credentials.
 * This class handles the transfer of login information between the client and server.
 * 
 * @author gradlemedium207
 * @version 1.0
 */
public class LoginDTO {
    
    private String username; // Username or email
    private String password; // Password
    private Boolean rememberMe; // Whether to remember the user
    
    /**
     * Default constructor for LoginDTO
     */
    public LoginDTO() {
        // Default constructor required for JSON/Jackson binding
    }
    
    /**
     * Constructor with all fields
     * 
     * @param username The username or email
     * @param password The password
     * @param rememberMe Whether to remember the user
     */
    public LoginDTO(String username, String password, Boolean rememberMe) {
        this.username = username;
        this.password = password;
        this.rememberMe = rememberMe;
    }
    
    /**
     * Get the username
     * 
     * @return The username or email
     */
    public String getUsername() {
        return username;
    }
    
    /**
     * Set the username
     * 
     * @param username The username or email to set
     */
    public void setUsername(String username) {
        this.username = username;
    }
    
    /**
     * Get the password
     * 
     * @return The password
     */
    public String getPassword() {
        return password;
    }
    
    /**
     * Set the password
     * 
     * @param password The password to set
     */
    public void setPassword(String password) {
        this.password = password;
    }
    
    /**
     * Get the remember me flag
     * 
     * @return Boolean indicating whether to remember the user
     */
    public Boolean getRememberMe() {
        return rememberMe;
    }
    
    /**
     * Set the remember me flag
     * 
     * @param rememberMe Whether to remember the user
     */
    public void setRememberMe(Boolean rememberMe) {
        this.rememberMe = rememberMe;
    }
    
    @Override
    public String toString() {
        // Security best practice: don't include password in toString()
        return "LoginDTO{" +
                "username='" + username + '\'' +
                ", rememberMe=" + rememberMe +
                '}';
    }
}