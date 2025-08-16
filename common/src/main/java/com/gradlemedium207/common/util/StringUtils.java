package com.gradlemedium207.common.util;

/**
 * Utility class for string operations including validation, formatting, 
 * normalization, and common string manipulations.
 * 
 * This class provides helper methods to perform various string operations
 * that are commonly used throughout the application.
 */
public final class StringUtils {

    /**
     * Private constructor to prevent instantiation of utility class.
     */
    private StringUtils() {
        throw new IllegalStateException("Utility class should not be instantiated");
    }

    /**
     * Checks if a string is null or empty.
     *
     * @param str the string to check, may be null
     * @return true if the string is null or empty
     */
    public static boolean isEmpty(String str) {
        return str == null || str.length() == 0;
    }

    /**
     * Checks if a string is not null and not empty.
     *
     * @param str the string to check, may be null
     * @return true if the string is not null and not empty
     */
    public static boolean isNotEmpty(String str) {
        return !isEmpty(str);
    }

    /**
     * Checks if a string is null, empty, or contains only whitespace.
     *
     * @param str the string to check, may be null
     * @return true if the string is null, empty, or contains only whitespace
     */
    public static boolean isBlank(String str) {
        if (isEmpty(str)) {
            return true;
        }
        
        // Check if string contains only whitespace
        for (int i = 0; i < str.length(); i++) {
            if (!Character.isWhitespace(str.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    /**
     * Checks if a string is not blank (not null, not empty, and not just whitespace).
     *
     * @param str the string to check, may be null
     * @return true if the string is not blank
     */
    public static boolean isNotBlank(String str) {
        return !isBlank(str);
    }

    /**
     * Trims a string and returns empty string if null.
     *
     * @param str the string to trim, may be null
     * @return the trimmed string or empty string if null
     */
    public static String trimToEmpty(String str) {
        return str == null ? "" : str.trim();
    }

    /**
     * Capitalizes the first character of a string.
     * 
     * <p>If the string is empty or null, it returns the input unchanged.</p>
     *
     * @param str the string to capitalize, may be null
     * @return the capitalized string or null/empty if input was null/empty
     */
    public static String capitalize(String str) {
        if (isEmpty(str)) {
            return str;
        }
        
        // If the string has only one character
        if (str.length() == 1) {
            return str.toUpperCase();
        }
        
        // Capitalize first character and append the rest
        return Character.toUpperCase(str.charAt(0)) + str.substring(1);
    }

    /**
     * Converts a string to camelCase format.
     * 
     * <p>Example: "hello_world" becomes "helloWorld"</p>
     * <p>Example: "HelloWorld" becomes "helloWorld"</p>
     *
     * @param str the string to convert, may be null
     * @return the camelCase formatted string or null if input was null
     */
    public static String toCamelCase(String str) {
        if (str == null) {
            return null;
        }
        
        // Handle empty strings
        if (str.isEmpty()) {
            return str;
        }
        
        // Split by common delimiters: spaces, underscores, hyphens
        String[] words = str.split("[ _-]");
        StringBuilder result = new StringBuilder(words[0].toLowerCase());
        
        // Convert remaining words to capitalized form
        for (int i = 1; i < words.length; i++) {
            if (!words[i].isEmpty()) {
                result.append(Character.toUpperCase(words[i].charAt(0)))
                      .append(words[i].substring(1).toLowerCase());
            }
        }
        
        return result.toString();
    }

    /**
     * Converts a string to snake_case format.
     * 
     * <p>Example: "helloWorld" becomes "hello_world"</p>
     * <p>Example: "HelloWorld" becomes "hello_world"</p>
     *
     * @param str the string to convert, may be null
     * @return the snake_case formatted string or null if input was null
     */
    public static String toSnakeCase(String str) {
        if (str == null) {
            return null;
        }
        
        if (str.isEmpty()) {
            return str;
        }

        // Replace camelCase with snake_case
        // First character should be lowercase
        StringBuilder result = new StringBuilder(Character.toLowerCase(str.charAt(0)));
        
        // Process remaining characters
        for (int i = 1; i < str.length(); i++) {
            char ch = str.charAt(i);
            
            // If character is uppercase, add underscore before it
            if (Character.isUpperCase(ch)) {
                result.append('_').append(Character.toLowerCase(ch));
            } else {
                result.append(ch);
            }
        }
        
        // Replace any remaining spaces, hyphens with underscores
        return result.toString().replace(' ', '_').replace('-', '_');
    }

    /**
     * Truncates a string to the specified maximum length.
     * 
     * <p>If the string is longer than the maxLength, it will be truncated to
     * maxLength characters and "..." will be appended to indicate truncation.</p>
     *
     * @param str the string to truncate, may be null
     * @param maxLength the maximum length allowed
     * @return the truncated string or null if input was null
     * @throws IllegalArgumentException if maxLength is negative
     */
    public static String truncate(String str, int maxLength) {
        if (maxLength < 0) {
            throw new IllegalArgumentException("Maximum length cannot be negative");
        }
        
        if (str == null) {
            return null;
        }
        
        if (str.length() <= maxLength) {
            return str;
        }
        
        // If maxLength is too small to fit the ellipsis
        if (maxLength <= 3) {
            return str.substring(0, maxLength);
        }
        
        // Truncate and add ellipsis
        return str.substring(0, maxLength - 3) + "...";
    }
}