package com.gradlemedium207.orderprocessing.util;

import com.gradlemedium207.orderprocessing.model.Order;
import com.gradlemedium207.orderprocessing.model.OrderItem;
import com.gradlemedium207.orderprocessing.enums.OrderStatus;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Currency;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Utility class providing helper methods for order operations.
 * Contains various methods for order calculations, formatting, and status checks.
 *
 * @author gradlemedium207
 */
public class OrderUtils {

    // Default tax rate used for calculations (as a percentage)
    private static final BigDecimal DEFAULT_TAX_RATE = new BigDecimal("0.07"); // 7%
    
    // Default shipping base rate
    private static final BigDecimal BASE_SHIPPING_RATE = new BigDecimal("5.99");
    
    // Default currency locale
    private static final Locale DEFAULT_LOCALE = Locale.US;
    
    // Large order threshold (orders above this amount may have different shipping calculation)
    private static final BigDecimal LARGE_ORDER_THRESHOLD = new BigDecimal("100.00");
    
    // Free shipping threshold
    private static final BigDecimal FREE_SHIPPING_THRESHOLD = new BigDecimal("75.00");
    
    // Date format for order number generation
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");

    /**
     * Private constructor to prevent instantiation
     */
    private OrderUtils() {
        throw new AssertionError("OrderUtils class should not be instantiated");
    }

    /**
     * Calculates total amount from order items
     *
     * @param orderItems list of order items
     * @return the calculated total amount
     */
    public static BigDecimal calculateOrderTotal(List<OrderItem> orderItems) {
        if (orderItems == null || orderItems.isEmpty()) {
            return BigDecimal.ZERO;
        }

        return orderItems.stream()
                .map(OrderItem::getSubtotal)
                .filter(amount -> amount != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Generates unique order number based on date and random UUID
     *
     * @return a unique order number string
     */
    public static String generateOrderNumber() {
        // Format: ORD-{Date}-{Random 8 chars}
        LocalDateTime now = LocalDateTime.now();
        String datePart = now.format(DATE_FORMATTER);
        
        // Generate random part (use first 8 chars from UUID)
        String randomPart = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
        
        return String.format("ORD-%s-%s", datePart, randomPart);
    }

    /**
     * Formats order status for display
     *
     * @param status the order status
     * @return formatted status string
     */
    public static String formatOrderStatus(OrderStatus status) {
        if (status == null) {
            return "Unknown";
        }
        
        return status.getDisplayName();
    }

    /**
     * Checks if order can be modified based on its current status
     *
     * @param order the order to check
     * @return true if order is modifiable, false otherwise
     */
    public static boolean isOrderModifiable(Order order) {
        if (order == null || order.getOrderStatus() == null) {
            return false;
        }
        
        // Orders can be modified only in these states
        return order.getOrderStatus() == OrderStatus.PENDING || 
               order.getOrderStatus() == OrderStatus.CONFIRMED;
    }

    /**
     * Checks if order can be cancelled based on its current status
     *
     * @param order the order to check
     * @return true if order is cancellable, false otherwise
     */
    public static boolean isOrderCancellable(Order order) {
        if (order == null || order.getOrderStatus() == null) {
            return false;
        }
        
        // Orders cannot be cancelled if they're already in these states
        return order.getOrderStatus() != OrderStatus.CANCELLED && 
               order.getOrderStatus() != OrderStatus.DELIVERED &&
               order.getOrderStatus() != OrderStatus.RETURNED;
    }

    /**
     * Calculates tax amount for order
     *
     * @param order the order
     * @return calculated tax amount
     */
    public static BigDecimal calculateTax(Order order) {
        if (order == null || order.getTotalAmount() == null) {
            return BigDecimal.ZERO;
        }
        
        // Calculate tax based on order total
        return order.getTotalAmount()
                .multiply(DEFAULT_TAX_RATE)
                .setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Calculates shipping cost for order.
     * Implements a simple shipping calculation logic:
     * - Free shipping for orders above a threshold
     * - Base rate plus percentage of order total for other orders
     *
     * @param order the order
     * @return calculated shipping cost
     */
    public static BigDecimal calculateShipping(Order order) {
        if (order == null || order.getTotalAmount() == null) {
            return BigDecimal.ZERO;
        }
        
        BigDecimal orderTotal = order.getTotalAmount();
        
        // Free shipping for orders above threshold
        if (orderTotal.compareTo(FREE_SHIPPING_THRESHOLD) >= 0) {
            return BigDecimal.ZERO;
        }
        
        // Base shipping rate for small orders
        if (orderTotal.compareTo(LARGE_ORDER_THRESHOLD) < 0) {
            return BASE_SHIPPING_RATE;
        }
        
        // For larger orders, add a percentage of the order total
        // FIXME: This is a simplified calculation that should be refined
        // based on actual shipping costs, weight, and distance
        BigDecimal shippingRate = new BigDecimal("0.02"); // 2% of order total
        return BASE_SHIPPING_RATE.add(
                orderTotal.multiply(shippingRate).setScale(2, RoundingMode.HALF_UP)
        );
    }

    /**
     * Formats currency amount for display using the default locale
     *
     * @param amount the amount to format
     * @return formatted currency string
     */
    public static String formatCurrency(BigDecimal amount) {
        if (amount == null) {
            amount = BigDecimal.ZERO;
        }
        
        NumberFormat currencyFormatter = NumberFormat.getCurrencyInstance(DEFAULT_LOCALE);
        return currencyFormatter.format(amount);
    }
    
    /**
     * Formats currency amount for display using the specified locale
     *
     * @param amount the amount to format
     * @param locale the locale to use for formatting
     * @return formatted currency string
     */
    public static String formatCurrency(BigDecimal amount, Locale locale) {
        if (amount == null) {
            amount = BigDecimal.ZERO;
        }
        
        if (locale == null) {
            locale = DEFAULT_LOCALE;
        }
        
        NumberFormat currencyFormatter = NumberFormat.getCurrencyInstance(locale);
        return currencyFormatter.format(amount);
    }
    
    /**
     * Get list of order items that are out of stock or low inventory
     * 
     * @param orderItems list of order items to check
     * @return list of order items with inventory issues
     * 
     * TODO: Implement integration with inventory system
     */
    public static List<OrderItem> getItemsWithInventoryIssues(List<OrderItem> orderItems) {
        if (orderItems == null || orderItems.isEmpty()) {
            return java.util.Collections.emptyList();
        }
        
        // This is a placeholder for actual inventory checking logic
        // In a real system, this would check against an inventory service
        return orderItems.stream()
                .filter(item -> {
                    // Placeholder logic - in reality would check against inventory system
                    return item.getQuantity() > 10; 
                })
                .collect(Collectors.toList());
    }
    
    /**
     * Calculates the grand total for an order including tax and shipping
     * 
     * @param order the order
     * @return the grand total including tax and shipping
     */
    public static BigDecimal calculateGrandTotal(Order order) {
        if (order == null) {
            return BigDecimal.ZERO;
        }
        
        BigDecimal subtotal = order.getTotalAmount() != null ? 
                order.getTotalAmount() : BigDecimal.ZERO;
        BigDecimal tax = calculateTax(order);
        BigDecimal shipping = calculateShipping(order);
        
        return subtotal.add(tax).add(shipping).setScale(2, RoundingMode.HALF_UP);
    }
}