package com.gradlemedium207.config.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.logging.Logger;

/**
 * Implementation of Spring Security's UserDetailsService that loads user-specific data.
 * It provides the core user information needed by Spring Security.
 */
@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    private static final Logger logger = Logger.getLogger(UserDetailsServiceImpl.class.getName());
    
    // TODO: Inject actual user repository or service when available
    // @Autowired
    // private UserRepository userRepository;

    /**
     * Loads user details by username.
     *
     * @param username the username to load
     * @return the user details
     * @throws UsernameNotFoundException if user not found
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // TODO: Replace this placeholder implementation with actual user lookup from database
        
        // FIXME: This is a placeholder implementation for development purposes only
        // In a real application, user details would be loaded from a database
        logger.warning("Using placeholder user details service implementation");
        
        if ("admin".equals(username)) {
            return new User(
                "admin",
                // This is a placeholder BCrypt hash for "password"
                "$2a$10$slYQmyNdGzTn7ZLBXBChFOC9f6kFjAqPhccnP6DxlWXx2lPk1C3G6",
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_ADMIN"))
            );
        }
        
        throw new UsernameNotFoundException("User not found with username: " + username);
        
        // Actual implementation would be something like:
        /*
        return userRepository.findByUsername(username)
            .map(user -> new User(
                user.getUsername(),
                user.getPassword(),
                user.getRoles().stream()
                    .map(role -> new SimpleGrantedAuthority(role.getName()))
                    .collect(Collectors.toList())
            ))
            .orElseThrow(() -> new UsernameNotFoundException("User not found with username: " + username));
        */
    }
}