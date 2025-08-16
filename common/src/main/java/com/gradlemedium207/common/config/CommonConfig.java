package com.gradlemedium207.common.config;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.ReloadableResourceBundleMessageSource;
import org.springframework.core.task.TaskExecutor;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import javax.validation.Validator;
import java.text.SimpleDateFormat;
import java.util.concurrent.TimeUnit;

/**
 * Common Configuration class that provides beans and configuration for utilities, 
 * validation, and shared components used throughout the application.
 * 
 * This configuration class defines and configures key beans like ObjectMapper for JSON processing,
 * validator for input validation, password encoder for security, task executor for
 * asynchronous operations, and message source for internationalization.
 */
@Configuration
public class CommonConfig {

    private static final String DEFAULT_DATE_FORMAT = "yyyy-MM-dd'T'HH:mm:ss.SSSZ";
    private static final int THREAD_POOL_CORE_SIZE = 5;
    private static final int THREAD_POOL_MAX_SIZE = 10;
    private static final int QUEUE_CAPACITY = 25;
    private static final String THREAD_NAME_PREFIX = "app-task-exec-";
    
    /**
     * Creates and configures Jackson ObjectMapper bean for JSON processing.
     * 
     * @return configured ObjectMapper instance
     */
    @Bean
    public ObjectMapper objectMapper() {
        ObjectMapper objectMapper = new ObjectMapper();
        
        // Configure ObjectMapper for common use cases
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        objectMapper.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
        objectMapper.setDateFormat(new SimpleDateFormat(DEFAULT_DATE_FORMAT));
        
        // FIXME: Consider adding additional modules for Java 8 date/time API support
        // objectMapper.registerModule(new JavaTimeModule());
        
        return objectMapper;
    }
    
    /**
     * Creates and configures JSR-303 validator bean for input validation.
     * 
     * @return configured Validator instance
     */
    @Bean
    public Validator validator() {
        LocalValidatorFactoryBean validatorFactoryBean = new LocalValidatorFactoryBean();
        validatorFactoryBean.setValidationMessageSource(messageSource());
        
        // TODO: Add custom validator configurations as needed
        
        return validatorFactoryBean;
    }
    
    /**
     * Creates BCrypt password encoder bean for secure password handling.
     * 
     * @return configured PasswordEncoder instance
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        // Using default strength of 10
        return new BCryptPasswordEncoder();
    }
    
    /**
     * Creates thread pool task executor for asynchronous operations.
     * 
     * @return configured TaskExecutor instance
     */
    @Bean
    public TaskExecutor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(THREAD_POOL_CORE_SIZE);
        executor.setMaxPoolSize(THREAD_POOL_MAX_SIZE);
        executor.setQueueCapacity(QUEUE_CAPACITY);
        executor.setThreadNamePrefix(THREAD_NAME_PREFIX);
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds((int) TimeUnit.MINUTES.toSeconds(5));
        
        // TODO: Consider implementing custom rejection handler
        
        return executor;
    }
    
    /**
     * Creates message source for internationalization support.
     * 
     * @return configured MessageSource instance
     */
    @Bean
    public MessageSource messageSource() {
        ReloadableResourceBundleMessageSource messageSource = new ReloadableResourceBundleMessageSource();
        messageSource.setBasename("classpath:messages/messages");
        messageSource.setDefaultEncoding("UTF-8");
        messageSource.setCacheSeconds(3600); // Cache for one hour
        
        return messageSource;
    }
}