package com.gradlemedium207.usermanagement.config;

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
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.gradlemedium207.usermanagement.security.JwtAuthenticationFilter;
import com.gradlemedium207.usermanagement.service.AuthenticationService;

import java.util.Arrays;

/**
 * Spring Security configuration for authentication and authorization.
 * This class configures security rules, authentication mechanisms, and CORS policies.
 */
@Configuration
@EnableWebSecurity
@EnableGlobalMethodSecurity(prePostEnabled = true)
public class SecurityConfig extends WebSecurityConfigurerAdapter {

    @Autowired
    private AuthenticationService authenticationService;
    
    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;
    
    /**
     * Configure HTTP security settings including URL-based security,
     * CSRF protection, session management, and authentication filters.
     * 
     * @param http The HttpSecurity to configure
     * @throws Exception If configuration fails
     */
    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
            .cors().configurationSource(corsConfigurationSource())
            .and()
            .csrf().disable()
            .authorizeRequests()
                .antMatchers("/api/auth/**").permitAll()
                .antMatchers("/api/public/**").permitAll()
                .antMatchers("/h2-console/**").permitAll() // For development only
                .antMatchers("/api/admin/**").hasRole("ADMIN")
                .anyRequest().authenticated()
            .and()
            .exceptionHandling()
            .and()
            .sessionManagement()
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS);
                
        // Add JWT filter before the standard authentication filter
        http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        
        // Allow frames for H2 console (for development only)
        // FIXME: Remove in production environment
        http.headers().frameOptions().disable();
    }
    
    /**
     * Creates a BCrypt password encoder bean for secure password hashing.
     * 
     * @return BCryptPasswordEncoder with strength 12
     */
    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        // Higher strength means more secure but slower processing
        return new BCryptPasswordEncoder(12);
    }

    /**
     * Exposes the authentication manager bean to be used in other components.
     * 
     * @return AuthenticationManager instance
     * @throws Exception If bean creation fails
     */
    @Bean
    @Override
    public AuthenticationManager authenticationManager() throws Exception {
        return super.authenticationManager();
    }
    
    /**
     * Configures CORS settings to allow cross-origin requests from specified origins.
     * 
     * @return Configured CORS source
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(Arrays.asList("http://localhost:3000", "https://app.gradlemedium207.com"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("Authorization", "Content-Type", "X-Requested-With"));
        configuration.setExposedHeaders(Arrays.asList("Authorization"));
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L);
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        
        return source;
    }
    
    /**
     * Configure the AuthenticationManagerBuilder with custom user details service.
     * 
     * @param auth The authentication manager builder
     * @throws Exception If configuration fails
     */
    @Override
    protected void configure(AuthenticationManagerBuilder auth) throws Exception {
        // TODO: Configure authentication with custom UserDetailsService
        // Example: auth.userDetailsService(userDetailsService).passwordEncoder(passwordEncoder());
    }
}