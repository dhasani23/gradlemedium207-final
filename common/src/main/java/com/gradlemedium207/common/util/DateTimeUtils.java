package com.gradlemedium207.common.util;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;

/**
 * Utility class for date and time operations including formatting, parsing,
 * timezone conversions, and date calculations.
 */
public final class DateTimeUtils {

    /**
     * Private constructor to prevent instantiation of utility class.
     */
    private DateTimeUtils() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
    
    /**
     * Formats a date according to the given pattern.
     *
     * @param date    the date to format
     * @param pattern the format pattern
     * @return the formatted date string
     * @throws IllegalArgumentException if the date is null or pattern is invalid
     */
    public static String formatDate(Date date, String pattern) {
        if (date == null) {
            throw new IllegalArgumentException("Date cannot be null");
        }
        
        if (pattern == null || pattern.isEmpty()) {
            throw new IllegalArgumentException("Pattern cannot be null or empty");
        }
        
        try {
            SimpleDateFormat sdf = new SimpleDateFormat(pattern);
            return sdf.format(date);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid date pattern: " + pattern, e);
        }
    }

    /**
     * Parses a date string according to the given pattern.
     *
     * @param dateStr the date string to parse
     * @param pattern the format pattern
     * @return the parsed Date object
     * @throws IllegalArgumentException if the dateStr cannot be parsed using the pattern
     */
    public static Date parseDate(String dateStr, String pattern) {
        if (dateStr == null || dateStr.isEmpty()) {
            throw new IllegalArgumentException("Date string cannot be null or empty");
        }
        
        if (pattern == null || pattern.isEmpty()) {
            throw new IllegalArgumentException("Pattern cannot be null or empty");
        }
        
        try {
            SimpleDateFormat sdf = new SimpleDateFormat(pattern);
            sdf.setLenient(false); // Strict parsing
            return sdf.parse(dateStr);
        } catch (ParseException e) {
            throw new IllegalArgumentException(
                    "Failed to parse date '" + dateStr + "' with pattern '" + pattern + "'", e);
        }
    }

    /**
     * Gets the current timestamp in milliseconds.
     *
     * @return the current timestamp in milliseconds
     */
    public static long getCurrentTimestamp() {
        return System.currentTimeMillis();
    }

    /**
     * Adds the specified number of days to a date.
     *
     * @param date the date to add days to
     * @param days the number of days to add (can be negative to subtract)
     * @return a new Date with the days added
     * @throws IllegalArgumentException if the date is null
     */
    public static Date addDays(Date date, int days) {
        if (date == null) {
            throw new IllegalArgumentException("Date cannot be null");
        }
        
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.add(Calendar.DAY_OF_MONTH, days);
        return calendar.getTime();
    }

    /**
     * Adds the specified number of hours to a date.
     *
     * @param date  the date to add hours to
     * @param hours the number of hours to add (can be negative to subtract)
     * @return a new Date with the hours added
     * @throws IllegalArgumentException if the date is null
     */
    public static Date addHours(Date date, int hours) {
        if (date == null) {
            throw new IllegalArgumentException("Date cannot be null");
        }
        
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.add(Calendar.HOUR_OF_DAY, hours);
        return calendar.getTime();
    }

    /**
     * Checks if date1 is before date2.
     *
     * @param date1 the first date
     * @param date2 the second date
     * @return true if date1 is before date2, false otherwise
     * @throws IllegalArgumentException if either date is null
     */
    public static boolean isDateBefore(Date date1, Date date2) {
        validateDatesNotNull(date1, date2);
        return date1.before(date2);
    }

    /**
     * Checks if date1 is after date2.
     *
     * @param date1 the first date
     * @param date2 the second date
     * @return true if date1 is after date2, false otherwise
     * @throws IllegalArgumentException if either date is null
     */
    public static boolean isDateAfter(Date date1, Date date2) {
        validateDatesNotNull(date1, date2);
        return date1.after(date2);
    }

    /**
     * Converts a date from given timezone to UTC.
     *
     * @param date     the date to convert
     * @param timeZone the source timezone ID (e.g., "America/New_York")
     * @return the date converted to UTC
     * @throws IllegalArgumentException if date is null or timeZone is invalid
     */
    public static Date convertToUtc(Date date, String timeZone) {
        if (date == null) {
            throw new IllegalArgumentException("Date cannot be null");
        }
        
        if (timeZone == null || timeZone.isEmpty()) {
            throw new IllegalArgumentException("TimeZone cannot be null or empty");
        }
        
        try {
            // Create a Calendar for the specified timezone
            Calendar sourceCal = Calendar.getInstance(TimeZone.getTimeZone(timeZone));
            sourceCal.setTime(date);
            
            // Get the time in milliseconds
            long timeInMillis = sourceCal.getTimeInMillis();
            
            // Create a Calendar for UTC timezone
            Calendar targetCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
            
            // Calculate the offset between timezones
            int offset = sourceCal.getTimeZone().getOffset(timeInMillis) - 
                         targetCal.getTimeZone().getOffset(timeInMillis);
            
            // Apply the offset
            return new Date(timeInMillis - offset);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid timezone: " + timeZone, e);
        }
    }
    
    /**
     * Helper method to validate that both dates are not null.
     *
     * @param date1 the first date
     * @param date2 the second date
     * @throws IllegalArgumentException if either date is null
     */
    private static void validateDatesNotNull(Date date1, Date date2) {
        if (date1 == null) {
            throw new IllegalArgumentException("First date cannot be null");
        }
        if (date2 == null) {
            throw new IllegalArgumentException("Second date cannot be null");
        }
    }
    
    // TODO: Add methods for date comparison with time precision
    
    // TODO: Add methods to work with specific date components (year, month, day)
    
    // FIXME: The timezone conversion may not correctly handle DST transitions
}