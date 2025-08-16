package com.gradlemedium207.orderprocessing.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.ApplicationEventPublisherAware;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.TaskExecutor;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Main configuration class for the order processing module.
 * 
 * This class centralizes configuration beans required for the order processing module
 * to function properly, including async processing, transaction management, and event publishing.
 */
@Configuration
public class OrderProcessingConfig {
    
    @Value("${order.processing.thread.core-pool-size:10}")
    private int corePoolSize;
    
    @Value("${order.processing.thread.max-pool-size:20}")
    private int maxPoolSize;
    
    @Value("${order.processing.thread.queue-capacity:100}")
    private int queueCapacity;
    
    @Value("${order.processing.thread.keep-alive-seconds:60}")
    private int keepAliveSeconds;
    
    @Value("${order.processing.thread.thread-name-prefix:order-processing-}")
    private String threadNamePrefix;
    
    @Value("${order.processing.max-retries:3}")
    private int maxRetries;
    
    @Value("${order.processing.inventory.reserve-timeout-seconds:300}")
    private int inventoryReserveTimeoutSeconds;
    
    /**
     * Creates configuration properties bean that encapsulates all order processing
     * related configuration properties.
     * 
     * @return OrderProcessingProperties containing all configuration values
     */
    @Bean
    public OrderProcessingProperties orderProcessingProperties() {
        OrderProcessingProperties properties = new OrderProcessingProperties();
        properties.setCorePoolSize(corePoolSize);
        properties.setMaxPoolSize(maxPoolSize);
        properties.setQueueCapacity(queueCapacity);
        properties.setKeepAliveSeconds(keepAliveSeconds);
        properties.setThreadNamePrefix(threadNamePrefix);
        properties.setMaxRetries(maxRetries);
        properties.setInventoryReserveTimeoutSeconds(inventoryReserveTimeoutSeconds);
        return properties;
    }
    
    /**
     * Creates event publisher bean for publishing order-related events.
     * 
     * @return ApplicationEventPublisher for event publishing
     */
    @Bean
    public ApplicationEventPublisher applicationEventPublisher() {
        // Spring will automatically inject the ApplicationEventPublisher
        // This method exists to make the dependency explicit
        return new ApplicationEventPublisher() {
            @Override
            public void publishEvent(Object event) {
                // This implementation will be replaced by Spring's
                // actual ApplicationEventPublisher implementation
                throw new UnsupportedOperationException("This is a placeholder that should be replaced by Spring");
            }
            
            @Override
            public void publishEvent(org.springframework.context.ApplicationEvent event) {
                // Implementation of the abstract method from ApplicationEventPublisher
                throw new UnsupportedOperationException("This is a placeholder that should be replaced by Spring");
            }
        };
    }
    
    /**
     * Creates task executor for asynchronous order processing tasks.
     * 
     * This executor is used for operations that can be executed asynchronously
     * like order notifications, inventory checks, etc.
     * 
     * @return ThreadPoolTaskExecutor configured for order processing
     */
    @Bean
    public TaskExecutor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(corePoolSize);
        executor.setMaxPoolSize(maxPoolSize);
        executor.setQueueCapacity(queueCapacity);
        executor.setKeepAliveSeconds(keepAliveSeconds);
        executor.setThreadNamePrefix(threadNamePrefix);
        
        // Reject execution handler strategy
        executor.setRejectedExecutionHandler(new java.util.concurrent.ThreadPoolExecutor.CallerRunsPolicy());
        
        // Initialize the executor
        executor.initialize();
        
        return executor;
    }
    
    /**
     * Creates transaction template for programmatic transactions.
     * 
     * This template is used for operations that require manual transaction management,
     * ensuring ACID properties for critical operations like order creation and payment.
     * 
     * @param transactionManager the platform transaction manager
     * @return TransactionTemplate configured for order processing
     */
    @Bean
    public TransactionTemplate transactionTemplate(PlatformTransactionManager transactionManager) {
        TransactionTemplate template = new TransactionTemplate(transactionManager);
        
        // Configure transaction attributes
        template.setIsolationLevel(TransactionTemplate.ISOLATION_READ_COMMITTED);
        template.setTimeout(30); // 30 seconds timeout
        
        // Default propagation behavior (PROPAGATION_REQUIRED)
        
        return template;
    }
    
    // TODO: Add additional configuration beans as needed for order processing
    
    // FIXME: Review transaction timeout settings for high-volume periods
}