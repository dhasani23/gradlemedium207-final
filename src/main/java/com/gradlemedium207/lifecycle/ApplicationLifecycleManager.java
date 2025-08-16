package com.gradlemedium207.lifecycle;

import com.gradlemedium207.common.service.LifecycleAware;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextClosedEvent;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Manages application lifecycle events, startup and shutdown procedures, 
 * and coordinates initialization and cleanup of all modules.
 * 
 * This service is responsible for:
 * 1. Managing the startup sequence of all application components
 * 2. Handling orderly shutdown of the application
 * 3. Registering and managing lifecycle-aware services
 * 4. Responding to Spring application events
 */
@Service
public class ApplicationLifecycleManager implements ApplicationListener<ApplicationEvent> {

    private static final Logger logger = LoggerFactory.getLogger(ApplicationLifecycleManager.class);
    
    @Autowired
    private ApplicationContext applicationContext;
    
    private List<LifecycleAware> lifecycleAwareServices = new ArrayList<>();
    private boolean applicationStarted = false;
    
    /**
     * Initializes the lifecycle manager after bean creation.
     * Auto-discovers all LifecycleAware services in the application context.
     */
    @PostConstruct
    public void init() {
        logger.info("Initializing ApplicationLifecycleManager");
        
        // Auto-discover lifecycle aware services
        applicationContext.getBeansOfType(LifecycleAware.class).values()
            .forEach(this::registerLifecycleAware);
            
        logger.info("Found {} lifecycle-aware services", lifecycleAwareServices.size());
    }
    
    /**
     * Handles application lifecycle events from Spring context.
     * Triggers appropriate initialization or shutdown sequences.
     * 
     * @param event The application event
     */
    @Override
    public void onApplicationEvent(ApplicationEvent event) {
        if (event instanceof ContextRefreshedEvent && !applicationStarted) {
            logger.info("Application context refreshed, starting application components");
            startupSequence();
            applicationStarted = true;
        } else if (event instanceof ContextClosedEvent) {
            logger.info("Application context closing, shutting down application components");
            shutdownSequence();
            applicationStarted = false;
        }
    }
    
    /**
     * Executes application startup sequence by initializing all registered
     * lifecycle-aware services in order of their priority.
     */
    public void startupSequence() {
        logger.info("Starting application components in sequence");
        
        try {
            // Sort by priority order (lower values first)
            List<LifecycleAware> sortedServices = lifecycleAwareServices.stream()
                .sorted(Comparator.comparing(LifecycleAware::getOrder))
                .collect(Collectors.toList());
            
            // Initialize each service
            for (LifecycleAware service : sortedServices) {
                try {
                    logger.info("Starting service: {}", service.getServiceName());
                    service.onStartup();
                    logger.info("Service started successfully: {}", service.getServiceName());
                } catch (Exception e) {
                    logger.error("Failed to start service: " + service.getServiceName(), e);
                    // FIXME: Determine whether to fail fast or continue with other services
                }
            }
            
            logger.info("Application startup sequence completed successfully");
        } catch (Exception e) {
            logger.error("Error during application startup sequence", e);
            // TODO: Implement recovery strategy for failed startup
        }
    }
    
    /**
     * Executes application shutdown sequence by shutting down all registered
     * lifecycle-aware services in reverse order of their priority.
     */
    public void shutdownSequence() {
        logger.info("Shutting down application components in sequence");
        
        try {
            // Sort by priority order (higher values first for shutdown)
            List<LifecycleAware> sortedServices = lifecycleAwareServices.stream()
                .sorted(Comparator.comparing(LifecycleAware::getOrder).reversed())
                .collect(Collectors.toList());
            
            // Shutdown each service
            for (LifecycleAware service : sortedServices) {
                try {
                    logger.info("Shutting down service: {}", service.getServiceName());
                    service.onShutdown();
                    logger.info("Service shut down successfully: {}", service.getServiceName());
                } catch (Exception e) {
                    logger.error("Error shutting down service: " + service.getServiceName(), e);
                    // Continue with other services even if one fails
                }
            }
            
            logger.info("Application shutdown sequence completed");
        } catch (Exception e) {
            logger.error("Error during application shutdown sequence", e);
        }
    }
    
    /**
     * Registers a lifecycle-aware service to be managed by this lifecycle manager.
     * Services can be registered programmatically if they are not auto-discovered.
     * 
     * @param service The lifecycle-aware service to register
     */
    public void registerLifecycleAware(LifecycleAware service) {
        if (service == null) {
            logger.warn("Attempted to register null lifecycle-aware service");
            return;
        }
        
        // Check for duplicates before adding
        if (lifecycleAwareServices.stream()
                .noneMatch(s -> s.getServiceName().equals(service.getServiceName()))) {
            lifecycleAwareServices.add(service);
            logger.info("Registered lifecycle-aware service: {} with priority {}", 
                    service.getServiceName(), service.getOrder());
        } else {
            logger.warn("Lifecycle-aware service already registered with name: {}", 
                    service.getServiceName());
        }
    }
    
    /**
     * Gets the list of all registered lifecycle-aware services.
     * 
     * @return List of lifecycle-aware services
     */
    public List<LifecycleAware> getLifecycleAwareServices() {
        return new ArrayList<>(lifecycleAwareServices);
    }
    
    /**
     * Checks if the application has been fully started.
     * 
     * @return true if the application has completed startup sequence
     */
    public boolean isApplicationStarted() {
        return applicationStarted;
    }
}