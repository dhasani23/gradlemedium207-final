package com.gradlemedium207.orderprocessing.service;

import com.gradlemedium207.orderprocessing.model.Order;
import com.gradlemedium207.orderprocessing.model.OrderItem;
import com.gradlemedium207.productcatalog.service.ProductService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Service for inventory management and availability checking.
 * 
 * This service acts as a coordinator between the Order Processing module
 * and the Product Catalog module's inventory management. It handles inventory 
 * reservation, validation, and release for orders.
 */
@Service
public class InventoryService {
    private static final Logger logger = LoggerFactory.getLogger(InventoryService.class);
    
    private final ProductService productService;
    
    // Cache to track reserved inventory that hasn't been confirmed yet
    // This is used to prevent race conditions between inventory checks and reservations
    private final Map<String, Integer> pendingReservations = new ConcurrentHashMap<>();

    /**
     * Constructor with required dependencies
     * 
     * @param productService Service for product operations
     */
    @Autowired
    public InventoryService(ProductService productService) {
        this.productService = productService;
    }

    /**
     * Checks if sufficient inventory is available for a product
     * 
     * @param productId Product ID to check
     * @param quantity Quantity needed
     * @return true if sufficient inventory is available, false otherwise
     */
    @Transactional(readOnly = true)
    public boolean checkInventoryAvailability(Long productId, Integer quantity) {
        if (productId == null || quantity == null || quantity <= 0) {
            logger.warn("Invalid parameters for inventory check: productId={}, quantity={}", productId, quantity);
            return false;
        }
        
        try {
            logger.debug("Checking inventory availability for product ID: {} with quantity: {}", productId, quantity);
            
            // Get pending reservations for this product, if any
            String reservationKey = getReservationKey(productId);
            int pendingQuantity = pendingReservations.getOrDefault(reservationKey, 0);
            
            // Check if product exists and has sufficient inventory
            boolean isAvailable = productService.getProductById(productId) != null &&
                                  productService.getInventoryByProductId(productId).isStockAvailable(quantity + pendingQuantity);
            
            logger.debug("Inventory availability result for product ID: {}, quantity: {}, pending: {}, available: {}", 
                    productId, quantity, pendingQuantity, isAvailable);
            
            return isAvailable;
        } catch (Exception e) {
            logger.error("Error checking inventory availability for product ID: " + productId, e);
            return false;
        }
    }

    /**
     * Reserves inventory for all items in an order
     * 
     * @param order The order containing items to reserve
     * @return true if all items were successfully reserved, false otherwise
     */
    @Transactional
    public boolean reserveInventory(Order order) {
        if (order == null || order.getOrderItems() == null || order.getOrderItems().isEmpty()) {
            logger.warn("Cannot reserve inventory for null or empty order");
            return false;
        }
        
        logger.debug("Attempting to reserve inventory for order ID: {}", order.getOrderId());
        
        List<OrderItem> items = order.getOrderItems();
        boolean allItemsReserved = true;
        List<OrderItem> successfullyReserved = new ArrayList<>();
        
        // First update pending reservations
        try {
            for (OrderItem item : items) {
                String reservationKey = getReservationKey(item.getProductId());
                Integer currentPending = pendingReservations.getOrDefault(reservationKey, 0);
                pendingReservations.put(reservationKey, currentPending + item.getQuantity());
            }
            
            // Then try to reserve each item
            for (OrderItem item : items) {
                if (productService.reserveProductInventory(item.getProductId(), item.getQuantity())) {
                    successfullyReserved.add(item);
                } else {
                    allItemsReserved = false;
                    break;
                }
            }
            
            // If any failed, release all previously reserved items
            if (!allItemsReserved) {
                for (OrderItem item : successfullyReserved) {
                    try {
                        productService.releaseProductInventory(item.getProductId(), item.getQuantity());
                    } catch (Exception e) {
                        logger.error("Error releasing inventory during reservation rollback for product ID: " + 
                                item.getProductId(), e);
                    }
                }
            }
            
            return allItemsReserved;
        } catch (Exception e) {
            logger.error("Error reserving inventory for order ID: " + order.getOrderId(), e);
            return false;
        } finally {
            // Clean up pending reservations if we failed
            if (!allItemsReserved) {
                for (OrderItem item : items) {
                    String reservationKey = getReservationKey(item.getProductId());
                    Integer currentPending = pendingReservations.getOrDefault(reservationKey, 0);
                    int newPending = Math.max(0, currentPending - item.getQuantity());
                    
                    if (newPending > 0) {
                        pendingReservations.put(reservationKey, newPending);
                    } else {
                        pendingReservations.remove(reservationKey);
                    }
                }
            }
        }
    }

    /**
     * Releases reserved inventory for an order
     * 
     * @param order The order containing items to release
     */
    @Transactional
    public void releaseInventory(Order order) {
        if (order == null || order.getOrderItems() == null || order.getOrderItems().isEmpty()) {
            logger.warn("Cannot release inventory for null or empty order");
            return;
        }
        
        logger.debug("Releasing inventory for order ID: {}", order.getOrderId());
        
        for (OrderItem item : order.getOrderItems()) {
            try {
                productService.releaseProductInventory(item.getProductId(), item.getQuantity());
                
                // Clean up pending reservations
                String reservationKey = getReservationKey(item.getProductId());
                Integer currentPending = pendingReservations.getOrDefault(reservationKey, 0);
                int newPending = Math.max(0, currentPending - item.getQuantity());
                
                if (newPending > 0) {
                    pendingReservations.put(reservationKey, newPending);
                } else {
                    pendingReservations.remove(reservationKey);
                }
            } catch (Exception e) {
                logger.error("Error releasing inventory for product ID: " + item.getProductId() + 
                        ", order ID: " + order.getOrderId(), e);
                // Continue releasing other items even if one fails
            }
        }
    }

    /**
     * Confirms the inventory reservation for an order
     * This method should be called after payment is confirmed
     * 
     * @param order The order to confirm inventory for
     */
    @Transactional
    public void confirmInventoryReservation(Order order) {
        if (order == null || order.getOrderItems() == null || order.getOrderItems().isEmpty()) {
            logger.warn("Cannot confirm inventory for null or empty order");
            return;
        }
        
        logger.debug("Confirming inventory reservation for order ID: {}", order.getOrderId());
        
        // Clean up pending reservations since they are now confirmed
        for (OrderItem item : order.getOrderItems()) {
            String reservationKey = getReservationKey(item.getProductId());
            Integer currentPending = pendingReservations.getOrDefault(reservationKey, 0);
            int newPending = Math.max(0, currentPending - item.getQuantity());
            
            if (newPending > 0) {
                pendingReservations.put(reservationKey, newPending);
            } else {
                pendingReservations.remove(reservationKey);
            }
        }
        
        // TODO: Implement any additional confirmation logic if needed
        // For example, updating inventory status or sending notifications
    }

    /**
     * Validates inventory for all items in order and returns validation errors
     * 
     * @param order The order to validate
     * @return List of error messages (empty if validation passed)
     */
    @Transactional(readOnly = true)
    public List<String> validateOrderInventory(Order order) {
        List<String> validationErrors = new ArrayList<>();
        
        if (order == null) {
            validationErrors.add("Order cannot be null");
            return validationErrors;
        }
        
        if (order.getOrderItems() == null || order.getOrderItems().isEmpty()) {
            validationErrors.add("Order must contain at least one item");
            return validationErrors;
        }
        
        logger.debug("Validating inventory for order ID: {}", order.getOrderId());
        
        for (OrderItem item : order.getOrderItems()) {
            try {
                Long productId = item.getProductId();
                Integer quantity = item.getQuantity();
                
                // Basic validation
                if (productId == null) {
                    validationErrors.add("Item with null product ID found in order");
                    continue;
                }
                
                if (quantity == null || quantity <= 0) {
                    validationErrors.add("Product ID " + productId + " has invalid quantity: " + quantity);
                    continue;
                }
                
                // Check if product exists
                if (productService.getProductById(productId) == null) {
                    validationErrors.add("Product ID " + productId + " not found");
                    continue;
                }
                
                // Check inventory availability
                if (!checkInventoryAvailability(productId, quantity)) {
                    validationErrors.add("Insufficient inventory for product ID " + productId + 
                            ", requested: " + quantity);
                }
            } catch (Exception e) {
                logger.error("Error validating inventory for an order item", e);
                validationErrors.add("Error validating product: " + e.getMessage());
            }
        }
        
        return validationErrors;
    }
    
    /**
     * Generate a unique key for tracking pending reservations
     * 
     * @param productId Product ID
     * @return String key for the reservation map
     */
    /**
     * Checks if sufficient inventory is available for all items in a list
     * 
     * @param orderItems List of order items to check
     * @return true if sufficient inventory is available for all items, false otherwise
     */
    @Transactional(readOnly = true)
    public boolean checkAvailability(List<com.gradlemedium207.orderprocessing.dto.OrderItemDto> orderItems) {
        if (orderItems == null || orderItems.isEmpty()) {
            logger.warn("Cannot check availability for null or empty items list");
            return false;
        }
        
        logger.debug("Checking inventory availability for {} items", orderItems.size());
        
        for (com.gradlemedium207.orderprocessing.dto.OrderItemDto item : orderItems) {
            if (item.getProductId() == null || item.getQuantity() == null || item.getQuantity() <= 0) {
                logger.warn("Invalid item in availability check: {}", item);
                return false;
            }
            
            if (!checkInventoryAvailability(item.getProductId(), item.getQuantity())) {
                logger.warn("Insufficient inventory for product ID: {}, quantity: {}", 
                          item.getProductId(), item.getQuantity());
                return false;
            }
        }
        
        return true;
    }
    private String getReservationKey(Long productId) {
        return "product-" + productId;
    }
}