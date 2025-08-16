package com.gradlemedium207.usermanagement.security;

import com.gradlemedium207.usermanagement.service.AuditLogService;
import com.gradlemedium207.usermanagement.service.JwtTokenService;
import com.gradlemedium207.usermanagement.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Filter for JWT token validation and authentication.
 * 
 * This filter intercepts all requests, extracts JWT tokens from Authorization headers,
 * validates them, and sets the authentication in Spring Security context if valid.
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenService jwtTokenService;
    private final UserService userService;
    private final AuditLogService auditLogService;

    /**
     * Constructor for dependency injection.
     *
     * @param jwtTokenService service for JWT token operations
     * @param userService service for user operations
     */
    @Autowired
    public JwtAuthenticationFilter(JwtTokenService jwtTokenService, UserService userService, AuditLogService auditLogService) {
        this.jwtTokenService = jwtTokenService;
        this.userService = userService;
        this.auditLogService = auditLogService;
    }

    /**
     * Core filter method that processes each request once.
     * Extracts JWT token, validates it, and sets authentication context if valid.
     *
     * @param request current HTTP request
     * @param response current HTTP response
     * @param filterChain filter chain for invoking the next filter
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, 
                                    FilterChain filterChain) throws ServletException, IOException {
        try {
            String token = getTokenFromRequest(request);
            
            if (token != null && jwtTokenService.validateToken(token)) {
                authenticateUser(token);
            }
        } catch (Exception e) {
            logger.error("Could not set user authentication in security context", e);
            // FIXME: Consider more robust error handling or custom error responses
        }
        
        filterChain.doFilter(request, response);
    }

    /**
     * Extracts JWT token from HTTP request.
     * Looks for "Authorization" header with "Bearer " prefix.
     *
     * @param request the HTTP request
     * @return the JWT token string, or null if not found or invalid format
     */
    private String getTokenFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        
        // TODO: Consider also checking for token in query parameters or cookies
        // for alternative authentication methods
        
        return null;
    }

    /**
     * Authenticates user based on JWT token.
     * Sets the authentication in Spring Security context.
     *
     * @param token the validated JWT token
     */
    private void authenticateUser(String token) {
        String username = jwtTokenService.getUsernameFromToken(token);
        
        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            // Get user roles from token
            Set<String> roles = jwtTokenService.getRolesFromToken(token);
            
            // Convert roles to Spring Security authorities
            Set<SimpleGrantedAuthority> authorities = roles.stream()
                    .map(role -> new SimpleGrantedAuthority("ROLE_" + role.toUpperCase()))
                    .collect(Collectors.toSet());
            
            // Create authentication token
            UsernamePasswordAuthenticationToken authentication = 
                    new UsernamePasswordAuthenticationToken(username, null, authorities);
            
            // Set authentication in context (no need to set details without request)
            SecurityContextHolder.getContext().setAuthentication(authentication);
            
            // Record successful authentication in audit log
            auditLogService.recordAuthSuccess(username, null, null);
            
            // Optional: Log successful authentication
            if (logger.isDebugEnabled()) {
                logger.debug("Authenticated user: " + username + " with roles: " + roles);
            }
        }
    }
}