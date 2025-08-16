package com.gradlemedium207.common.enums;

/**
 * Enumeration for sorting order values used in data retrieval and pagination.
 * This enum provides constants for specifying the direction of sorting
 * in queries and data processing operations.
 *
 * @since 1.0
 */
public enum SortOrder {
    
    /**
     * Ascending sort order, arranges data from lowest to highest values.
     * For example: A to Z, 0 to 9, oldest to newest.
     */
    ASC,
    
    /**
     * Descending sort order, arranges data from highest to lowest values.
     * For example: Z to A, 9 to 0, newest to oldest.
     */
    DESC;

    /**
     * Returns the default sort order when none is specified.
     *
     * @return the default sort order (ASC)
     */
    public static SortOrder getDefault() {
        return ASC;
    }
    
    /**
     * Safely converts a string to a SortOrder enum value.
     * Returns the default sort order (ASC) if the provided value is null or invalid.
     *
     * @param value the string representation of the sort order
     * @return the corresponding SortOrder enum value, or default if invalid
     */
    public static SortOrder fromString(String value) {
        if (value == null) {
            return getDefault();
        }
        
        try {
            return valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            // FIXME: Consider logging this conversion failure in a production environment
            return getDefault();
        }
    }
    
    /**
     * Checks if this sort order is ascending.
     *
     * @return true if the sort order is ASC, false otherwise
     */
    public boolean isAscending() {
        return this == ASC;
    }
    
    /**
     * Checks if this sort order is descending.
     *
     * @return true if the sort order is DESC, false otherwise
     */
    public boolean isDescending() {
        return this == DESC;
    }
    
    /**
     * Returns the opposite sort order.
     * If ASC, returns DESC. If DESC, returns ASC.
     *
     * @return the opposite sort order
     */
    public SortOrder reverse() {
        return this == ASC ? DESC : ASC;
    }
    
    // TODO: Consider adding methods to convert to database-specific order syntax
    // for different database systems (SQL, MongoDB, etc.)
}