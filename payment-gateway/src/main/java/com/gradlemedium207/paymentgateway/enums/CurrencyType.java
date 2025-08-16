package com.gradlemedium207.paymentgateway.enums;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;

/**
 * Enumeration for supported currencies in the payment gateway system.
 * Includes conversion utilities to convert between different currency types.
 * 
 * @author Payment Gateway Team
 * @version 1.0
 */
public enum CurrencyType {
    USD("US Dollar", "$", "840"),
    EUR("Euro", "€", "978"),
    GBP("British Pound", "£", "826"),
    JPY("Japanese Yen", "¥", "392"),
    CAD("Canadian Dollar", "C$", "124"),
    AUD("Australian Dollar", "A$", "036"),
    CHF("Swiss Franc", "CHF", "756"),
    CNY("Chinese Yuan", "¥", "156"),
    INR("Indian Rupee", "₹", "356"),
    SGD("Singapore Dollar", "S$", "702");

    private static final Map<CurrencyType, Map<CurrencyType, BigDecimal>> CONVERSION_RATES = new HashMap<>();
    
    static {
        // Initialize default conversion rates (as of a specific date)
        // These should be updated from an external service in a real application
        initializeConversionRate(USD, EUR, new BigDecimal("0.92"));
        initializeConversionRate(USD, GBP, new BigDecimal("0.79"));
        initializeConversionRate(USD, JPY, new BigDecimal("149.50"));
        initializeConversionRate(USD, CAD, new BigDecimal("1.35"));
        initializeConversionRate(USD, AUD, new BigDecimal("1.52"));
        initializeConversionRate(USD, CHF, new BigDecimal("0.87"));
        initializeConversionRate(USD, CNY, new BigDecimal("7.14"));
        initializeConversionRate(USD, INR, new BigDecimal("83.42"));
        initializeConversionRate(USD, SGD, new BigDecimal("1.34"));
        
        initializeConversionRate(EUR, GBP, new BigDecimal("0.86"));
        initializeConversionRate(EUR, JPY, new BigDecimal("162.50"));
        
        // Additional conversions can be added as needed
        // FIXME: Implement a mechanism to update conversion rates regularly from a financial service API
    }

    private final String displayName;
    private final String symbol;
    private final String numericCode; // ISO 4217 numeric code

    /**
     * Constructor for CurrencyType
     * 
     * @param displayName Human-readable currency name
     * @param symbol Currency symbol
     * @param numericCode ISO 4217 numeric currency code
     */
    CurrencyType(String displayName, String symbol, String numericCode) {
        this.displayName = displayName;
        this.symbol = symbol;
        this.numericCode = numericCode;
    }

    /**
     * Gets the display name of the currency
     * 
     * @return The display name
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Gets the currency symbol
     * 
     * @return The symbol
     */
    public String getSymbol() {
        return symbol;
    }

    /**
     * Gets the ISO 4217 numeric code
     * 
     * @return The numeric code
     */
    public String getNumericCode() {
        return numericCode;
    }
    
    /**
     * Format an amount with this currency's symbol
     * 
     * @param amount The amount to format
     * @return Formatted amount with currency symbol
     */
    public String format(BigDecimal amount) {
        if (amount == null) {
            return symbol + "0.00";
        }
        
        // For JPY, we don't show decimal places
        if (this == JPY) {
            return symbol + amount.setScale(0, RoundingMode.HALF_UP).toString();
        }
        
        return symbol + amount.setScale(2, RoundingMode.HALF_UP).toString();
    }

    /**
     * Initialize conversion rates between two currencies
     * 
     * @param from Source currency
     * @param to Target currency
     * @param rate Conversion rate from source to target
     */
    private static void initializeConversionRate(CurrencyType from, CurrencyType to, BigDecimal rate) {
        // Ensure maps exist
        CONVERSION_RATES.computeIfAbsent(from, k -> new HashMap<>());
        CONVERSION_RATES.computeIfAbsent(to, k -> new HashMap<>());
        
        // Set direct conversion rate
        CONVERSION_RATES.get(from).put(to, rate);
        
        // Set inverse conversion rate
        CONVERSION_RATES.get(to).put(from, BigDecimal.ONE.divide(rate, 10, RoundingMode.HALF_UP));
    }
    
    /**
     * Convert an amount from this currency to another currency
     * 
     * @param amount Amount in this currency
     * @param targetCurrency Target currency to convert to
     * @return Amount in target currency
     * @throws IllegalArgumentException if conversion rate is not available
     */
    public BigDecimal convert(BigDecimal amount, CurrencyType targetCurrency) {
        if (this == targetCurrency) {
            return amount; // Same currency, no conversion needed
        }
        
        // Try direct conversion
        BigDecimal conversionRate = getConversionRate(this, targetCurrency);
        if (conversionRate != null) {
            return amount.multiply(conversionRate).setScale(
                targetCurrency == JPY ? 0 : 2, RoundingMode.HALF_UP);
        }
        
        // Try conversion via USD as base currency
        if (this != USD && targetCurrency != USD) {
            BigDecimal toUSD = getConversionRate(this, USD);
            BigDecimal fromUSD = getConversionRate(USD, targetCurrency);
            
            if (toUSD != null && fromUSD != null) {
                return amount.multiply(toUSD).multiply(fromUSD).setScale(
                    targetCurrency == JPY ? 0 : 2, RoundingMode.HALF_UP);
            }
        }
        
        // TODO: Implement more sophisticated conversion paths if direct or USD path not available
        throw new IllegalArgumentException(
                "Conversion rate not available from " + this + " to " + targetCurrency);
    }
    
    /**
     * Get conversion rate between two currencies
     * 
     * @param from Source currency
     * @param to Target currency
     * @return Conversion rate or null if not available
     */
    public static BigDecimal getConversionRate(CurrencyType from, CurrencyType to) {
        Map<CurrencyType, BigDecimal> ratesFromSource = CONVERSION_RATES.get(from);
        return ratesFromSource != null ? ratesFromSource.get(to) : null;
    }
    
    /**
     * Update conversion rate between two currencies
     * 
     * @param from Source currency
     * @param to Target currency
     * @param newRate New conversion rate
     */
    public static void updateConversionRate(CurrencyType from, CurrencyType to, BigDecimal newRate) {
        initializeConversionRate(from, to, newRate);
    }
    
    /**
     * Find a currency type by its ISO numeric code
     * 
     * @param numericCode ISO 4217 numeric code
     * @return Matching CurrencyType or null if not found
     */
    public static CurrencyType findByNumericCode(String numericCode) {
        if (numericCode == null || numericCode.isEmpty()) {
            return null;
        }
        
        for (CurrencyType currency : values()) {
            if (currency.getNumericCode().equals(numericCode)) {
                return currency;
            }
        }
        
        return null;
    }
    
    /**
     * Find a currency type by its display name (case-insensitive)
     * 
     * @param name Display name to search
     * @return Matching CurrencyType or null if not found
     */
    public static CurrencyType findByDisplayName(String name) {
        if (name == null || name.isEmpty()) {
            return null;
        }
        
        for (CurrencyType currency : values()) {
            if (currency.getDisplayName().equalsIgnoreCase(name)) {
                return currency;
            }
        }
        
        return null;
    }
}