package com.gradlemedium207.config.cache;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.concurrent.ConcurrentMapCache;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.cache.interceptor.CacheErrorHandler;
import org.springframework.cache.interceptor.KeyGenerator;
import org.springframework.cache.interceptor.SimpleCacheErrorHandler;
import org.springframework.cache.support.CompositeCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.util.StringUtils;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Cache configuration that sets up application-level caching strategies,
 * cache managers, and cache eviction policies for improved performance.
 *
 * This configuration enables caching across the application and provides:
 * 1. Primary cache manager for application-wide caching needs
 * 2. Custom key generator for more efficient cache key generation
 * 3. Error handler for graceful degradation when cache operations fail
 */
@Configuration
@EnableCaching
public class CacheConfiguration {

    private static final Logger logger = LoggerFactory.getLogger(CacheConfiguration.class);
    
    // Common cache names used throughout the application
    private static final String PRODUCTS_CACHE = "products";
    private static final String USERS_CACHE = "users";
    private static final String ORDERS_CACHE = "orders";
    private static final String CATALOG_CACHE = "catalog";
    private static final String SETTINGS_CACHE = "settings";

    /**
     * Creates and configures the application cache manager
     * 
     * @return the primary cache manager used by the application
     */
    @Bean
    @Primary
    public CacheManager cacheManager() {
        logger.info("Initializing application cache manager");
        
        // Create a list of cache managers that will be composed into one
        List<CacheManager> cacheManagers = new ArrayList<>();
        
        // Set up primary in-memory cache manager with specific cache configurations
        ConcurrentMapCacheManager primaryCacheManager = new ConcurrentMapCacheManager() {
            @Override
            protected ConcurrentMapCache createConcurrentMapCache(final String name) {
                return new ConcurrentMapCache(
                    name,
                    CacheCustomizer.createConcurrentMapWithExpiry(1000, 30, TimeUnit.MINUTES),
                    false);
            }
        };
        
        // Register all cache names that should be initialized at startup
        primaryCacheManager.setCacheNames(Arrays.asList(
            PRODUCTS_CACHE, 
            USERS_CACHE, 
            ORDERS_CACHE, 
            CATALOG_CACHE, 
            SETTINGS_CACHE
        ));
        
        cacheManagers.add(primaryCacheManager);
        
        // TODO: Add Redis cache manager for distributed caching in clustered environments
        
        // FIXME: Consider TTL settings for different cache types based on data volatility
        
        // Create a composite cache manager that will delegate to the appropriate manager
        CompositeCacheManager compositeCacheManager = new CompositeCacheManager();
        compositeCacheManager.setCacheManagers(cacheManagers);
        compositeCacheManager.setFallbackToNoOpCache(true); // Allows graceful operation if no cache is available
        
        return compositeCacheManager;
    }

    /**
     * Creates custom cache key generator
     * 
     * The custom key generator creates cache keys based on:
     * - Target class name
     * - Method name
     * - Method parameters
     * 
     * This ensures unique and consistent cache keys across the application.
     *
     * @return the custom key generator
     */
    @Bean
    public KeyGenerator cacheKeyGenerator() {
        logger.debug("Initializing custom cache key generator");
        
        return new KeyGenerator() {
            @Override
            public Object generate(Object target, Method method, Object... params) {
                StringBuilder sb = new StringBuilder();
                sb.append(target.getClass().getSimpleName());
                sb.append(":");
                sb.append(method.getName());
                
                if (params != null && params.length > 0) {
                    sb.append(":");
                    for (Object param : params) {
                        if (param != null) {
                            sb.append(param.toString());
                            sb.append("-");
                        } else {
                            sb.append("null-");
                        }
                    }
                    // Remove the trailing dash
                    if (sb.charAt(sb.length() - 1) == '-') {
                        sb.deleteCharAt(sb.length() - 1);
                    }
                }
                
                String key = sb.toString();
                logger.trace("Generated cache key: {}", key);
                return key;
            }
        };
    }

    /**
     * Creates cache error handler for handling cache exceptions
     * 
     * This handler ensures that the application continues to function
     * even if cache operations fail, providing graceful degradation.
     *
     * @return the cache error handler
     */
    @Bean
    public CacheErrorHandler cacheErrorHandler() {
        logger.debug("Initializing cache error handler");
        
        return new SimpleCacheErrorHandler() {
            @Override
            public void handleCacheGetError(RuntimeException exception, org.springframework.cache.Cache cache, Object key) {
                logger.error("Error getting from cache '{}' with key '{}': {}", 
                    cache.getName(), key, exception.getMessage());
                super.handleCacheGetError(exception, cache, key);
            }

            @Override
            public void handleCachePutError(RuntimeException exception, org.springframework.cache.Cache cache, 
                                           Object key, Object value) {
                logger.error("Error putting to cache '{}' with key '{}': {}", 
                    cache.getName(), key, exception.getMessage());
                super.handleCachePutError(exception, cache, key, value);
            }

            @Override
            public void handleCacheEvictError(RuntimeException exception, org.springframework.cache.Cache cache, Object key) {
                logger.error("Error evicting from cache '{}' with key '{}': {}", 
                    cache.getName(), key, exception.getMessage());
                super.handleCacheEvictError(exception, cache, key);
            }

            @Override
            public void handleCacheClearError(RuntimeException exception, org.springframework.cache.Cache cache) {
                logger.error("Error clearing cache '{}': {}", cache.getName(), exception.getMessage());
                super.handleCacheClearError(exception, cache);
            }
        };
    }
    
    /**
     * Inner utility class for cache customization functionality
     */
    private static class CacheCustomizer {
        /**
         * Creates a concurrent map with entry expiration
         * 
         * @param initialCapacity initial capacity of the map
         * @param expiration expiration time
         * @param timeUnit time unit for expiration
         * @return configured concurrent map
         */
        public static java.util.concurrent.ConcurrentMap<Object, Object> createConcurrentMapWithExpiry(
                int initialCapacity, long expiration, TimeUnit timeUnit) {
            return com.google.common.cache.CacheBuilder.newBuilder()
                    .initialCapacity(initialCapacity)
                    .expireAfterWrite(expiration, timeUnit)
                    .build()
                    .asMap();
        }
    }
}