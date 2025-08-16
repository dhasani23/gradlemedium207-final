package com.gradlemedium207.config.security;

import com.gradlemedium207.config.properties.ApplicationProperties;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Security configuration that defines authentication and authorization rules, 
 * CORS settings, and JWT configuration for the application.
 * 
 * This class configures Spring Security to use JWT-based authentication
 * and sets up appropriate security policies.
 */
@Configuration
@EnableWebSecurity
@EnableGlobalMethodSecurity(prePostEnabled = true)
public class SecurityConfiguration extends WebSecurityConfigurerAdapter {

    /**
     * Application properties for security configuration.
     */
    @Autowired
    private ApplicationProperties applicationProperties;
    
    @Autowired
    private UserDetailsService userDetailsService;

    /**
     * Configures global authentication manager with user details and password encoder.
     *
     * @param auth the authentication manager builder
     * @throws Exception if an error occurs during authentication configuration
     */
    @Autowired
    public void configureGlobal(AuthenticationManagerBuilder auth) throws Exception {
        // Configure AuthenticationManager so that it knows where to load user for matching credentials
        auth.userDetailsService(userDetailsService).passwordEncoder(passwordEncoder());
    }

    /**
     * Creates a BCrypt password encoder bean.
     *
     * @return the password encoder
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        // Use BCrypt for password hashing with default strength (10)
        // TODO: Consider increasing strength parameter for higher security (trade-off with performance)
        return new BCryptPasswordEncoder();
    }

    /**
     * Creates authentication manager bean required for authentication.
     *
     * @return the authentication manager
     * @throws Exception if an error occurs during authentication manager creation
     */
    @Bean
    @Override
    public AuthenticationManager authenticationManagerBean() throws Exception {
        return super.authenticationManagerBean();
    }

    /**
     * Configures HTTP security settings.
     *
     * @param http the HTTP security configuration object
     * @throws Exception if an error occurs during security configuration
     */
    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
            // Disable CSRF as we're using stateless JWT authentication
            .csrf().disable()
            
            // Set entry point for handling authentication exceptions
            .exceptionHandling().authenticationEntryPoint(jwtAuthenticationEntryPoint()).and()
            
            // Use stateless session management (no server-side session)
            .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS).and()
            
            // Configure authorization rules for specific endpoints
            .authorizeRequests()
                // Allow public access to authentication endpoints
                .antMatchers("/api/auth/**").permitAll()
                
                // Allow public access to Swagger/OpenAPI documentation
                .antMatchers("/v2/api-docs", "/swagger-resources/**", "/swagger-ui.html", "/webjars/**").permitAll()
                
                // Allow public access to health check endpoints
                .antMatchers("/actuator/health", "/actuator/info").permitAll()
                
                // Require authentication for all other endpoints
                .anyRequest().authenticated();
        
        // Add JWT authentication filter before the standard UsernamePasswordAuthenticationFilter
        http.addFilterBefore(jwtAuthenticationFilter(), UsernamePasswordAuthenticationFilter.class);
        
        // FIXME: Consider enabling CORS configuration for production use
        // http.cors();
        
        // Disable HTTP basic authentication
        http.httpBasic().disable();
    }

    /**
     * Creates JWT authentication entry point.
     *
     * @return the authentication entry point
     */
    @Bean
    public AuthenticationEntryPoint jwtAuthenticationEntryPoint() {
        return new JwtAuthenticationEntryPoint();
    }

    /**
     * Creates JWT authentication filter.
     *
     * @return the JWT authentication filter
     */
    @Bean
    public JwtAuthenticationFilter jwtAuthenticationFilter() {
        return new JwtAuthenticationFilter();
    }
}