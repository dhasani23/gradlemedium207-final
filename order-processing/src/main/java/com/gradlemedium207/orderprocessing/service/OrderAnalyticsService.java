package com.gradlemedium207.orderprocessing.service;

import com.gradlemedium207.orderprocessing.dto.OrderAnalyticsDto;
import com.gradlemedium207.orderprocessing.enums.OrderStatus;
import com.gradlemedium207.orderprocessing.model.Order;
import com.gradlemedium207.orderprocessing.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Service providing order analytics and reporting capabilities.
 * This service processes order data to generate meaningful insights and statistics.
 */
@Service
public class OrderAnalyticsService {

    private final OrderRepository orderRepository;

    /**
     * Constructor with dependency injection.
     *
     * @param orderRepository Repository for order data access
     */
    @Autowired
    public OrderAnalyticsService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    /**
     * Generates order statistics for the given date range.
     * 
     * @param startDate Start date for the analysis (inclusive)
     * @param endDate End date for the analysis (inclusive)
     * @return OrderAnalyticsDto containing the calculated statistics
     */
    @Transactional(readOnly = true)
    public OrderAnalyticsDto getOrderStatistics(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException("Start date and end date cannot be null");
        }
        
        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("End date cannot be before start date");
        }

        OrderAnalyticsDto analytics = new OrderAnalyticsDto(startDate, endDate);
        
        // Get all orders in the date range
        List<Order> orders = orderRepository.findOrdersByDateRange(startDate.atStartOfDay(), endDate.plusDays(1).atStartOfDay());
        
        // Calculate total order count
        analytics.setTotalOrderCount(orders.size());
        
        // Calculate total revenue
        BigDecimal totalRevenue = orders.stream()
                .map(Order::getTotalAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        analytics.setTotalRevenue(totalRevenue);
        
        // Calculate average order value
        if (!orders.isEmpty()) {
            BigDecimal averageValue = totalRevenue.divide(
                    new BigDecimal(orders.size()), 2, RoundingMode.HALF_UP);
            analytics.setAverageOrderValue(averageValue);
        } else {
            analytics.setAverageOrderValue(BigDecimal.ZERO);
        }
        
        // Get orders by status
        Map<OrderStatus, Long> ordersByStatus = getOrdersByStatus(startDate, endDate);
        analytics.setOrdersByStatus(ordersByStatus);
        
        // Get daily order counts
        Map<LocalDate, Long> dailyOrders = getDailyOrderCounts(orders);
        analytics.setDailyOrderCounts(dailyOrders);
        
        // Get top customer IDs (default 10)
        List<Long> topCustomers = getTopCustomers(10);
        analytics.setTopCustomerIds(topCustomers);
        
        return analytics;
    }

    /**
     * Returns count of orders grouped by status for the given date range.
     *
     * @param startDate Start date for the analysis (inclusive)
     * @param endDate End date for the analysis (inclusive)
     * @return Map with order status as key and count as value
     */
    @Transactional(readOnly = true)
    public Map<OrderStatus, Long> getOrdersByStatus(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException("Start date and end date cannot be null");
        }
        
        List<Order> orders = orderRepository.findOrdersByDateRange(startDate.atStartOfDay(), endDate.plusDays(1).atStartOfDay());
        
        // Group orders by status and count
        Map<OrderStatus, Long> result = orders.stream()
                .collect(Collectors.groupingBy(
                    Order::getOrderStatus,
                    Collectors.counting()
                ));
        
        // Ensure all statuses have an entry, even if count is zero
        for (OrderStatus status : OrderStatus.values()) {
            result.putIfAbsent(status, 0L);
        }
        
        return result;
    }

    /**
     * Calculates total revenue for the given date range.
     *
     * @param startDate Start date for the analysis (inclusive)
     * @param endDate End date for the analysis (inclusive)
     * @return Total revenue as BigDecimal
     */
    @Transactional(readOnly = true)
    public BigDecimal getTotalRevenue(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException("Start date and end date cannot be null");
        }
        
        List<Order> orders = orderRepository.findOrdersByDateRange(startDate.atStartOfDay(), endDate.plusDays(1).atStartOfDay());
        
        // Sum up total revenue
        return orders.stream()
                .map(Order::getTotalAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Returns the top customers by order value within all time.
     *
     * @param limit Number of top customers to return
     * @return List of customer IDs ordered by total spending
     */
    @Transactional(readOnly = true)
    public List<Long> getTopCustomers(Integer limit) {
        if (limit == null || limit <= 0) {
            throw new IllegalArgumentException("Limit must be a positive integer");
        }
        
        // Use repository method to get top customers
        return orderRepository.findTopCustomersByOrderValue(limit);
    }

    /**
     * Returns order trends for the last specified days.
     *
     * @param days Number of days to include in the trend analysis
     * @return Map with date as key and order count as value
     */
    @Transactional(readOnly = true)
    public Map<LocalDate, Long> getOrderTrends(Integer days) {
        if (days == null || days <= 0) {
            throw new IllegalArgumentException("Days must be a positive integer");
        }
        
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(days - 1); // Inclusive of today
        
        List<Order> orders = orderRepository.findOrdersByDateRange(startDate.atStartOfDay(), endDate.plusDays(1).atStartOfDay());
        
        // Create a map with all dates in range, initialized with zero counts
        Map<LocalDate, Long> result = generateDateRangeMap(startDate, endDate);
        
        // Update counts from actual orders
        Map<LocalDate, Long> actualCounts = getDailyOrderCounts(orders);
        result.putAll(actualCounts);
        
        return result;
    }
    
    /**
     * Groups orders by date and counts them.
     *
     * @param orders List of orders to analyze
     * @return Map with date as key and order count as value
     */
    private Map<LocalDate, Long> getDailyOrderCounts(List<Order> orders) {
        return orders.stream()
                .collect(Collectors.groupingBy(
                    order -> order.getOrderDate().toLocalDate(),
                    Collectors.counting()
                ));
    }
    
    /**
     * Generates a map with all dates in the range as keys and zero counts as values.
     *
     * @param startDate Start date (inclusive)
     * @param endDate End date (inclusive)
     * @return Map with all dates in range initialized with zero counts
     */
    private Map<LocalDate, Long> generateDateRangeMap(LocalDate startDate, LocalDate endDate) {
        long numOfDays = ChronoUnit.DAYS.between(startDate, endDate) + 1;
        
        // Generate a stream of consecutive dates
        return Stream.iterate(startDate, date -> date.plusDays(1))
                .limit(numOfDays)
                .collect(Collectors.toMap(
                    date -> date,
                    date -> 0L,
                    (a, b) -> b,
                    LinkedHashMap::new // Preserves order
                ));
    }
    
    // TODO: Add methods for more detailed analytics like product popularity, conversion rates, etc.
    // FIXME: Optimize queries for large datasets by using native SQL with proper indexing
}