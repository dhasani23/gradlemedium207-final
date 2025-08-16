package com.gradlemedium207.orderprocessing.dto;

import com.gradlemedium207.orderprocessing.enums.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;

/**
 * DTO for order analytics and reporting data.
 * 
 * This class encapsulates data related to order analytics for a specific period,
 * including totals for different order statuses and financial calculations.
 */
public class OrderAnalyticsDto {

    // Total number of orders in the reporting period
    private Long totalOrders;
    
    // Total revenue generated in the reporting period
    private BigDecimal totalRevenue;
    
    // Average order value (AOV) in the reporting period
    private BigDecimal averageOrderValue;
    
    // Number of completed orders in the reporting period
    private Long completedOrders;
    
    // Number of cancelled orders in the reporting period
    private Long cancelledOrders;
    
    // Number of pending orders in the reporting period
    private Long pendingOrders;
    
    // Start date of the analytics period
    private LocalDate startDate;
    
    // End date of the analytics period
    private LocalDate endDate;
    
    // Map of order status counts
    private Map<OrderStatus, Long> ordersByStatus;
    
    // Map of daily order counts
    private Map<LocalDate, Long> dailyOrderCounts;
    
    // List of top customer IDs
    private List<Long> topCustomerIds;

    /**
     * Default constructor.
     */
    public OrderAnalyticsDto() {
        // Initialize with default values
        this.totalOrders = 0L;
        this.totalRevenue = BigDecimal.ZERO;
        this.averageOrderValue = BigDecimal.ZERO;
        this.completedOrders = 0L;
        this.cancelledOrders = 0L;
        this.pendingOrders = 0L;
        this.ordersByStatus = new HashMap<>();
        this.dailyOrderCounts = new HashMap<>();
        this.topCustomerIds = new ArrayList<>();
    }

    /**
     * Constructor with required fields.
     * 
     * @param totalOrders Total number of orders
     * @param totalRevenue Total revenue
     * @param completedOrders Number of completed orders
     * @param cancelledOrders Number of cancelled orders
     * @param pendingOrders Number of pending orders
     * @param startDate Start date of the analytics period
     * @param endDate End date of the analytics period
     */
    public OrderAnalyticsDto(Long totalOrders, BigDecimal totalRevenue,
                            Long completedOrders, Long cancelledOrders, Long pendingOrders,
                            LocalDate startDate, LocalDate endDate) {
        this.totalOrders = totalOrders;
        this.totalRevenue = totalRevenue;
        this.completedOrders = completedOrders;
        this.cancelledOrders = cancelledOrders;
        this.pendingOrders = pendingOrders;
        this.startDate = startDate;
        this.endDate = endDate;
        this.ordersByStatus = new HashMap<>();
        this.dailyOrderCounts = new HashMap<>();
        this.topCustomerIds = new ArrayList<>();
        
        // Calculate average order value if possible
        if (totalOrders != null && totalOrders > 0 && totalRevenue != null) {
            this.averageOrderValue = totalRevenue.divide(
                    new BigDecimal(totalOrders), 
                    2, 
                    BigDecimal.ROUND_HALF_UP);
        } else {
            this.averageOrderValue = BigDecimal.ZERO;
        }
    }
    
    /**
     * Constructor with start and end dates only.
     * 
     * @param startDate Start date of the analytics period
     * @param endDate End date of the analytics period
     */
    public OrderAnalyticsDto(LocalDate startDate, LocalDate endDate) {
        this();
        this.startDate = startDate;
        this.endDate = endDate;
    }

    /**
     * Calculates order completion rate as a percentage.
     * 
     * @return The percentage of completed orders out of total orders,
     *         or 0.0 if there are no orders
     */
    public Double calculateCompletionRate() {
        if (totalOrders == null || totalOrders == 0L) {
            return 0.0;
        }
        
        return (completedOrders.doubleValue() / totalOrders.doubleValue()) * 100.0;
    }

    /**
     * Calculates order cancellation rate as a percentage.
     * 
     * @return The percentage of cancelled orders out of total orders,
     *         or 0.0 if there are no orders
     */
    public Double calculateCancellationRate() {
        if (totalOrders == null || totalOrders == 0L) {
            return 0.0;
        }
        
        return (cancelledOrders.doubleValue() / totalOrders.doubleValue()) * 100.0;
    }

    /**
     * Validates if the analytics period is valid.
     * 
     * @return true if the period is valid (startDate before or equal to endDate),
     *         false otherwise
     */
    public boolean isValidPeriod() {
        if (startDate == null || endDate == null) {
            return false;
        }
        
        return !startDate.isAfter(endDate);
    }

    // Getters and setters

    public Long getTotalOrders() {
        return totalOrders;
    }

    public void setTotalOrders(Long totalOrders) {
        this.totalOrders = totalOrders;
        
        // Recalculate average order value if needed
        if (this.totalOrders != null && this.totalOrders > 0 && this.totalRevenue != null) {
            this.averageOrderValue = this.totalRevenue.divide(
                    new BigDecimal(this.totalOrders), 
                    2, 
                    BigDecimal.ROUND_HALF_UP);
        }
    }
    
    /**
     * Sets the total order count.
     * 
     * @param count The total order count
     */
    public void setTotalOrderCount(int count) {
        this.totalOrders = (long) count;
    }

    public BigDecimal getTotalRevenue() {
        return totalRevenue;
    }

    public void setTotalRevenue(BigDecimal totalRevenue) {
        this.totalRevenue = totalRevenue;
        
        // Recalculate average order value if needed
        if (this.totalOrders != null && this.totalOrders > 0 && totalRevenue != null) {
            this.averageOrderValue = totalRevenue.divide(
                    new BigDecimal(this.totalOrders), 
                    2, 
                    BigDecimal.ROUND_HALF_UP);
        }
    }

    public BigDecimal getAverageOrderValue() {
        return averageOrderValue;
    }

    public void setAverageOrderValue(BigDecimal averageOrderValue) {
        // This setter is provided for completeness, but average order value
        // is typically calculated based on totalOrders and totalRevenue
        this.averageOrderValue = averageOrderValue;
    }

    public Long getCompletedOrders() {
        return completedOrders;
    }

    public void setCompletedOrders(Long completedOrders) {
        this.completedOrders = completedOrders;
    }

    public Long getCancelledOrders() {
        return cancelledOrders;
    }

    public void setCancelledOrders(Long cancelledOrders) {
        this.cancelledOrders = cancelledOrders;
    }

    public Long getPendingOrders() {
        return pendingOrders;
    }

    public void setPendingOrders(Long pendingOrders) {
        this.pendingOrders = pendingOrders;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }
    
    public Map<OrderStatus, Long> getOrdersByStatus() {
        return ordersByStatus;
    }
    
    public void setOrdersByStatus(Map<OrderStatus, Long> ordersByStatus) {
        this.ordersByStatus = ordersByStatus;
    }
    
    public Map<LocalDate, Long> getDailyOrderCounts() {
        return dailyOrderCounts;
    }
    
    public void setDailyOrderCounts(Map<LocalDate, Long> dailyOrderCounts) {
        this.dailyOrderCounts = dailyOrderCounts;
    }
    
    public List<Long> getTopCustomerIds() {
        return topCustomerIds;
    }
    
    public void setTopCustomerIds(List<Long> topCustomerIds) {
        this.topCustomerIds = topCustomerIds;
    }

    @Override
    public String toString() {
        return "OrderAnalyticsDto{" +
                "totalOrders=" + totalOrders +
                ", totalRevenue=" + totalRevenue +
                ", averageOrderValue=" + averageOrderValue +
                ", completedOrders=" + completedOrders +
                ", cancelledOrders=" + cancelledOrders +
                ", pendingOrders=" + pendingOrders +
                ", startDate=" + startDate +
                ", endDate=" + endDate +
                ", ordersByStatus=" + ordersByStatus +
                ", dailyOrderCounts=" + dailyOrderCounts +
                ", topCustomerIds=" + topCustomerIds +
                '}';
    }
}