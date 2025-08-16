package com.gradlemedium207.usermanagement.security;

import com.gradlemedium207.usermanagement.model.Role;
import com.gradlemedium207.usermanagement.model.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.ArrayList;
import java.util.Collection;
import java.util.stream.Collectors;

/**
 * Custom user details implementation for Spring Security.
 * This class adapts our domain User model to Spring Security's UserDetails interface,
 * enabling seamless integration with Spring Security authentication mechanisms.
 * It provides methods to access user credentials and account status information.
 */
public class CustomUserDetails implements UserDetails {

    private static final long serialVersionUID = 1L;
    
    /**
     * The user entity that this UserDetails represents
     */
    private final User user;
    
    /**
     * Collection of granted authorities (roles and permissions) for this user
     */
    private final Collection<? extends GrantedAuthority> authorities;

    /**
     * Constructs a new CustomUserDetails for the specified user
     *
     * @param user the user entity
     */
    public CustomUserDetails(User user) {
        this.user = user;
        this.authorities = convertAuthorities(user);
    }

    /**
     * Gets the authorities granted to the user
     *
     * @return the authorities, sorted by natural key (never null)
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    /**
     * Gets the password used to authenticate the user
     *
     * @return the password
     */
    @Override
    public String getPassword() {
        return user.getPasswordHash();
    }

    /**
     * Gets the username used to authenticate the user
     *
     * @return the username
     */
    @Override
    public String getUsername() {
        return user.getUsername();
    }

    /**
     * Indicates whether the user's account has expired
     *
     * @return true if the user's account is valid (non-expired), false otherwise
     */
    @Override
    public boolean isAccountNonExpired() {
        // In this implementation, accounts don't expire
        return true;
    }

    /**
     * Indicates whether the user is locked or unlocked
     *
     * @return true if the user is not locked, false otherwise
     */
    @Override
    public boolean isAccountNonLocked() {
        // Consider a user locked if they are not active
        return user.isActive();
    }

    /**
     * Indicates whether the user's credentials (password) has expired
     *
     * @return true if the user's credentials are valid (non-expired), false otherwise
     */
    @Override
    public boolean isCredentialsNonExpired() {
        // In this implementation, credentials don't expire
        return true;
    }

    /**
     * Indicates whether the user is enabled or disabled
     *
     * @return true if the user is enabled, false otherwise
     */
    @Override
    public boolean isEnabled() {
        // A user is enabled if they are active and have verified their email
        return user.isActive() && user.isEmailVerified();
    }
    
    /**
     * Gets the underlying user entity
     *
     * @return the user entity
     */
    public User getUser() {
        return user;
    }
    
    /**
     * Converts user roles to Spring Security GrantedAuthority objects
     * 
     * @param user the user whose roles are to be converted
     * @return collection of granted authorities
     */
    private Collection<? extends GrantedAuthority> convertAuthorities(User user) {
        Collection<GrantedAuthority> authorities = new ArrayList<>();
        
        // Add roles as authorities with ROLE_ prefix (Spring Security convention)
        for (Role role : user.getRoles()) {
            authorities.add(new SimpleGrantedAuthority("ROLE_" + role.getName().toUpperCase()));
            
            // Add permissions as authorities for fine-grained control
            // This converts each permission to a GrantedAuthority
            authorities.addAll(role.getPermissions().stream()
                .map(permission -> new SimpleGrantedAuthority(
                    permission.getResource().toUpperCase() + "_" + permission.getAction().toUpperCase()))
                .collect(Collectors.toList()));
        }
        
        return authorities;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        
        CustomUserDetails that = (CustomUserDetails) o;
        return getUsername() != null && getUsername().equals(that.getUsername());
    }
    
    @Override
    public int hashCode() {
        return getUsername() != null ? getUsername().hashCode() : 0;
    }
}