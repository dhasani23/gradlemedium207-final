package com.gradlemedium207.common.constants;

/**
 * CommonConstants
 * 
 * Central repository for all application-wide constants including status codes, default values,
 * configuration keys, and system-wide enumerations.
 * 
 * This class provides a single source of truth for common constants used throughout
 * the application, ensuring consistency and making maintenance easier.
 */
public final class CommonConstants {

    /**
     * Private constructor to prevent instantiation
     */
    private CommonConstants() {
        // This constructor is intentionally empty. Nothing special is needed here.
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
    
    /**
     * Default page size for paginated queries
     */
    public static final int DEFAULT_PAGE_SIZE = 20;
    
    /**
     * Maximum allowed page size for paginated queries
     * 
     * This limits the number of records that can be requested in a single API call
     * to prevent excessive resource usage.
     */
    public static final int MAX_PAGE_SIZE = 100;
    
    /**
     * Default field name for sorting operations
     * 
     * When no specific sort field is provided, this field will be used
     */
    public static final String DEFAULT_SORT_FIELD = "id";
    
    /**
     * Standard date-time format used throughout the application
     * 
     * ISO 8601 format: yyyy-MM-dd'T'HH:mm:ss.SSSZ
     */
    public static final String DATE_TIME_FORMAT = "yyyy-MM-dd'T'HH:mm:ss.SSSZ";
    
    /**
     * Standard date format used throughout the application
     */
    public static final String DATE_FORMAT = "yyyy-MM-dd";
    
    /**
     * Generic success message for API responses
     */
    public static final String SUCCESS_MESSAGE = "Operation completed successfully";
    
    /**
     * Default character encoding used in the application
     * 
     * UTF-8 is used to ensure proper handling of international characters
     * and symbols across all application components.
     */
    public static final String DEFAULT_ENCODING = "UTF-8";
    
    // FIXME: Add application-specific error message constants
    
    // TODO: Consider adding common HTTP status code constants
    
    // TODO: Consider adding common file extensions and MIME types used in the application
}