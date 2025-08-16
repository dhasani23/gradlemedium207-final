package com.gradlemedium207.usermanagement.security;

import com.gradlemedium207.usermanagement.model.Role;
import com.gradlemedium207.usermanagement.model.User;
import com.gradlemedium207.usermanagement.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

/**
 * Implementation of UserDetailsService for Spring Security integration.
 * This service loads user-specific data for authentication purposes and
 * creates UserDetails objects that Spring Security can use for authentication and validation.
 */
@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    private static final Logger LOGGER = Logger.getLogger(UserDetailsServiceImpl.class.getName());
    
    private final UserRepository userRepository;

    /**
     * Constructor for dependency injection
     * 
     * @param userRepository repository for user entities
     */
    @Autowired
    public UserDetailsServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Load user by username for authentication.
     * This method is required by the UserDetailsService interface and is used by Spring Security
     * during the authentication process.
     *
     * @param username the username to load (can be either username or email)
     * @return a UserDetails object containing the user's authentication and authorization details
     * @throws UsernameNotFoundException if the user is not found
     */
    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        LOGGER.log(Level.INFO, "Loading user details for authentication: {0}", username);
        
        // Try to find user by username or email
        Optional<User> userOptional = userRepository.findByUsernameOrEmail(username, username);
        
        // If user not found, throw UsernameNotFoundException
        User user = userOptional.orElseThrow(() -> {
            LOGGER.log(Level.WARNING, "User not found with username/email: {0}", username);
            return new UsernameNotFoundException("User not found with username or email: " + username);
        });
        
        // Check if user is active
        if (!user.isActive()) {
            LOGGER.log(Level.WARNING, "User account is not active: {0}", username);
            throw new UsernameNotFoundException("User account is not active: " + username);
        }
        
        // Create and return UserDetails
        return createUserDetails(user);
    }

    /**
     * Create user details from user entity.
     * This method transforms our domain User object into a Spring Security UserDetails object.
     *
     * @param user the user entity
     * @return a CustomUserDetails object
     */
    @Transactional(readOnly = true)
    public CustomUserDetails createUserDetails(User user) {
        return new CustomUserDetails(user);
    }

    /**
     * Get authorities for a user.
     * This method extracts the granted authorities (roles and permissions) from a user entity.
     *
     * @param user the user entity
     * @return a collection of GrantedAuthority objects
     */
    @Transactional(readOnly = true)
    public Collection<? extends GrantedAuthority> getAuthorities(User user) {
        Collection<GrantedAuthority> authorities = new ArrayList<>();
        
        // Add roles as authorities with ROLE_ prefix (Spring Security convention)
        for (Role role : user.getRoles()) {
            authorities.add(new SimpleGrantedAuthority("ROLE_" + role.getName().toUpperCase()));
            
            // Add permissions as authorities for fine-grained control
            authorities.addAll(role.getPermissions().stream()
                .map(permission -> new SimpleGrantedAuthority(
                    permission.getResource().toUpperCase() + "_" + permission.getAction().toUpperCase()))
                .collect(Collectors.toList()));
        }
        
        return authorities;
    }
    
    // TODO: Implement caching for frequently requested user details to improve performance
    
    // FIXME: Consider implementing additional validation for user account status beyond just active check
}