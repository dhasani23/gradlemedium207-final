package com.gradlemedium207.orderprocessing.controller;

import com.gradlemedium207.orderprocessing.dto.CreateOrderRequest;
import com.gradlemedium207.orderprocessing.dto.OrderDto;
import com.gradlemedium207.orderprocessing.enums.OrderStatus;
import com.gradlemedium207.orderprocessing.service.OrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for order management operations including creation, 
 * retrieval, and status updates.
 * Exposes endpoints for creating, retrieving, updating, and cancelling orders.
 * 
 * @author gradlemedium207
 */
@RestController
@RequestMapping("/api/orders")
public class OrderController {
    
    private static final Logger logger = LoggerFactory.getLogger(OrderController.class);
    
    /**
     * Service for order operations
     */
    private final OrderService orderService;
    
    /**
     * Constructor for dependency injection
     * 
     * @param orderService Service for order operations
     */
    @Autowired
    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }
    
    /**
     * Creates a new order based on the provided request
     * 
     * @param request The order creation request containing order details
     * @return ResponseEntity with the created OrderDto or error status
     */
    @PostMapping
    public ResponseEntity<OrderDto> createOrder(@RequestBody CreateOrderRequest request) {
        logger.info("Creating new order from request");
        
        try {
            OrderDto createdOrder = orderService.createOrder(request);
            logger.info("Order created successfully with ID: {}", createdOrder.getId());
            return new ResponseEntity<>(createdOrder, HttpStatus.CREATED);
        } catch (Exception e) {
            logger.error("Failed to create order: {}", e.getMessage(), e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Retrieves an order by its ID
     * 
     * @param orderId The ID of the order to retrieve
     * @return ResponseEntity with the OrderDto or appropriate error status
     */
    @GetMapping("/{orderId}")
    public ResponseEntity<OrderDto> getOrder(@PathVariable Long orderId) {
        logger.info("Retrieving order with ID: {}", orderId);
        
        try {
            OrderDto order = orderService.getOrderById(orderId);
            if (order != null) {
                return new ResponseEntity<>(order, HttpStatus.OK);
            } else {
                logger.warn("Order with ID {} not found", orderId);
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }
        } catch (Exception e) {
            logger.error("Error retrieving order {}: {}", orderId, e.getMessage(), e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Updates the status of an order
     * 
     * @param orderId The ID of the order to update
     * @param status The new status to set
     * @return ResponseEntity with the updated OrderDto or error status
     */
    @PutMapping("/{orderId}/status")
    public ResponseEntity<OrderDto> updateOrderStatus(
            @PathVariable Long orderId, 
            @RequestBody OrderStatus status) {
        
        logger.info("Updating order {} status to: {}", orderId, status);
        
        try {
            // Validate if status change is allowed
            if (status == null) {
                return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
            }
            
            OrderDto updatedOrder = orderService.updateOrderStatus(orderId, status);
            if (updatedOrder != null) {
                logger.info("Order {} status updated to: {}", orderId, status);
                return new ResponseEntity<>(updatedOrder, HttpStatus.OK);
            } else {
                logger.warn("Order with ID {} not found or status update not allowed", orderId);
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }
        } catch (IllegalStateException e) {
            // This exception is thrown when status transition is not allowed
            logger.warn("Invalid status transition for order {}: {}", orderId, e.getMessage());
            return new ResponseEntity<>(HttpStatus.CONFLICT);
        } catch (Exception e) {
            logger.error("Error updating order {} status: {}", orderId, e.getMessage(), e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Cancels an order if it's in a cancellable state
     * 
     * @param orderId The ID of the order to cancel
     * @return ResponseEntity with no content if successful, or error status
     */
    @DeleteMapping("/{orderId}")
    public ResponseEntity<Void> cancelOrder(@PathVariable Long orderId) {
        logger.info("Cancelling order with ID: {}", orderId);
        
        try {
            boolean cancelled = orderService.cancelOrder(orderId);
            if (cancelled) {
                logger.info("Order {} cancelled successfully", orderId);
                return new ResponseEntity<>(HttpStatus.NO_CONTENT);
            } else {
                logger.warn("Order with ID {} not found or cannot be cancelled", orderId);
                return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
            }
        } catch (IllegalStateException e) {
            // This exception is thrown when the order cannot be cancelled due to its current state
            logger.warn("Cannot cancel order {}: {}", orderId, e.getMessage());
            return new ResponseEntity<>(HttpStatus.CONFLICT);
        } catch (Exception e) {
            logger.error("Error cancelling order {}: {}", orderId, e.getMessage(), e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Retrieves all orders for a specific user
     * 
     * @param userId The ID of the user whose orders to retrieve
     * @return ResponseEntity with a list of OrderDtos or error status
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<OrderDto>> getUserOrders(@PathVariable Long userId) {
        logger.info("Retrieving orders for user with ID: {}", userId);
        
        try {
            List<OrderDto> orders = orderService.getOrdersByUserId(userId);
            if (orders.isEmpty()) {
                logger.info("No orders found for user {}", userId);
                return new ResponseEntity<>(orders, HttpStatus.OK);
            }
            
            logger.info("Found {} orders for user {}", orders.size(), userId);
            return new ResponseEntity<>(orders, HttpStatus.OK);
        } catch (Exception e) {
            logger.error("Error retrieving orders for user {}: {}", userId, e.getMessage(), e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    // TODO: Add endpoint for batch order processing
    // TODO: Add endpoint for order history retrieval
    // FIXME: Improve error handling with more specific exception types
}