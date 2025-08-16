package com.gradlemedium207.common.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.auditing.DateTimeProvider;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

import java.util.Calendar;

/**
 * Configuration class for JPA auditing that enables automatic creation and modification date tracking for entities.
 * 
 * This class configures the Spring Data JPA auditing functionality to automatically update 
 * creation and modification dates on entities that extend BaseEntity. It also provides 
 * implementations for auditor aware and datetime provider beans.
 * 
 * The auditing support works with the fields defined in BaseEntity:
 * - createdDate
 * - updatedDate
 * - createdBy
 * - updatedBy
 */
@Configuration
@EnableJpaAuditing(auditorAwareRef = "auditorProvider", dateTimeProviderRef = "dateTimeProvider")
public class AuditingConfig {

    /**
     * Provides the current auditor (user) for JPA auditing.
     * 
     * This implementation returns the current user's username or ID for tracking who created or modified entities.
     * The implementation retrieves the current user from the security context when available,
     * otherwise returns a default system user identifier.
     * 
     * @return AuditorAware implementation that provides the current user
     */
    @Bean
    public AuditorAware<String> auditorProvider() {
        return new AuditorAware<String>() {
            @Override
            public String getCurrentAuditor() {
                // TODO: Integrate with actual security context when available
                // For example: return SecurityContextHolder.getContext().getAuthentication().getName();
                
                // FIXME: Currently returns a hard-coded value, should be replaced with actual user retrieval
                return "system";
            }
        };
    }

    /**
     * Provides the current date and time for JPA auditing.
     * 
     * This implementation returns the current timestamp to be used for creation and modification dates
     * in the audited entities. It uses the system default time zone for the timestamps.
     * 
     * @return DateTimeProvider implementation that provides the current date and time
     */
    @Bean
    public DateTimeProvider dateTimeProvider() {
        return new DateTimeProvider() {
            @Override
            public Calendar getNow() {
                return Calendar.getInstance();
            }
        };
    }
}