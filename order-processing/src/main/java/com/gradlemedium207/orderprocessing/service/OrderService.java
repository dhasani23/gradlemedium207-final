package com.gradlemedium207.orderprocessing.service;

import com.gradlemedium207.orderprocessing.dto.CreateOrderRequest;
import com.gradlemedium207.orderprocessing.dto.OrderDto;
import com.gradlemedium207.orderprocessing.dto.OrderItemDto;
import com.gradlemedium207.orderprocessing.enums.OrderStatus;
import com.gradlemedium207.orderprocessing.exception.OrderNotFoundException;
import com.gradlemedium207.orderprocessing.model.Order;
import com.gradlemedium207.orderprocessing.model.OrderItem;
import com.gradlemedium207.orderprocessing.repository.OrderRepository;
import com.gradlemedium207.productcatalog.service.ProductService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Core service for order business logic including creation, validation, and lifecycle management.
 * This service handles the entire order lifecycle from creation to completion.
 */
@Service
public class OrderService {
    
    private static final Logger logger = LoggerFactory.getLogger(OrderService.class);
    
    private final OrderRepository orderRepository;
    private final InventoryService inventoryService;
    private final OrderStateMachineService orderStateMachineService;
    private final NotificationService notificationService;
    private final ProductService productService;

    /**
     * Constructor for OrderService with required dependencies.
     *
     * @param orderRepository Repository for order data access
     * @param inventoryService Service for inventory management
     * @param orderStateMachineService Service for order state management
     * @param notificationService Service for sending notifications
     * @param productService Service for product operations
     */
    @Autowired
    public OrderService(OrderRepository orderRepository, 
                       InventoryService inventoryService,
                       OrderStateMachineService orderStateMachineService,
                       NotificationService notificationService,
                       ProductService productService) {
        this.orderRepository = orderRepository;
        this.inventoryService = inventoryService;
        this.orderStateMachineService = orderStateMachineService;
        this.notificationService = notificationService;
        this.productService = productService;
    }

    /**
     * Creates a new order from the provided request.
     * Validates inventory availability before creating the order.
     *
     * @param createOrderRequest The request containing order details
     * @return The created order entity as OrderDto
     * @throws IllegalArgumentException if request is invalid
     */
    @Transactional
    public OrderDto createOrder(CreateOrderRequest createOrderRequest) {
        Order order = createOrderEntity(createOrderRequest);
        return convertToDto(order);
    }
    
    /**
     * Creates a new order entity from the provided request.
     * Validates inventory availability before creating the order.
     *
     * @param createOrderRequest The request containing order details
     * @return The created order entity
     * @throws IllegalArgumentException if request is invalid
     */
    @Transactional
    private Order createOrderEntity(CreateOrderRequest createOrderRequest) {
        if (createOrderRequest == null) {
            throw new IllegalArgumentException("Order request cannot be null");
        }
        
        logger.info("Creating new order for user: {}", createOrderRequest.getUserId());
        
        // TODO: Add validation for the request
        
        // Check inventory availability
        if (!inventoryService.checkAvailability(createOrderRequest.getOrderItems())) {
            logger.warn("Insufficient inventory for order items");
            throw new IllegalStateException("One or more items are out of stock");
        }
        
        // Create the order entity from request
        Order order = new Order();
        order.setUserId(createOrderRequest.getUserId());
        order.setShippingAddress(createOrderRequest.getShippingAddress());
        
        // Add order items
        createOrderRequest.getOrderItems().forEach(itemRequest -> {
            // TODO: Convert request item to OrderItem and add to order
        });
        
        // Initialize the order with PENDING status
        order.setOrderStatus(OrderStatus.PENDING);
        
        // Save the order
        Order savedOrder = orderRepository.save(order);
        
        // Reserve inventory for the order items
        inventoryService.reserveInventory(savedOrder);
        
        // Initialize state machine for the order
        orderStateMachineService.initializeStateMachine(savedOrder);
        
        // Send order confirmation notification
        notificationService.sendOrderConfirmation(savedOrder);
        
        logger.info("Order created successfully with ID: {}", savedOrder.getOrderId());
        
        return savedOrder;
    }

    /**
     * Retrieves an order by its ID.
     *
     * @param orderId The ID of the order to retrieve
     * @return The requested order as OrderDto
     * @throws OrderNotFoundException if the order doesn't exist
     */
    @Transactional(readOnly = true)
    public OrderDto getOrderById(Long orderId) throws OrderNotFoundException {
        Order order = findOrderById(orderId);
        return convertToDto(order);
    }
    
    /**
     * Retrieves an order entity by its ID.
     *
     * @param orderId The ID of the order to retrieve
     * @return The requested order entity
     * @throws OrderNotFoundException if the order doesn't exist
     */
    @Transactional(readOnly = true)
    public Order findOrderById(Long orderId) throws OrderNotFoundException {
        if (orderId == null) {
            throw new IllegalArgumentException("Order ID cannot be null");
        }
        
        logger.debug("Retrieving order with ID: {}", orderId);
        
        Order order = orderRepository.findOne(orderId);
        if (order == null) {
            logger.warn("Order not found with ID: {}", orderId);
            throw new OrderNotFoundException("Order not found with ID: " + orderId);
        }
        return order;
    }

    /**
     * Updates the status of an order.
     *
     * @param orderId The ID of the order to update
     * @param status The new status to set
     * @return The updated order as OrderDto
     * @throws OrderNotFoundException if the order doesn't exist
     * @throws IllegalStateException if the status transition is invalid
     */
    @Transactional
    public OrderDto updateOrderStatus(Long orderId, OrderStatus status) throws OrderNotFoundException {
        Order updatedOrder = updateOrderStatusEntity(orderId, status);
        return convertToDto(updatedOrder);
    }
    
    /**
     * Updates the status of an order entity.
     *
     * @param orderId The ID of the order to update
     * @param status The new status to set
     * @return The updated order entity
     * @throws OrderNotFoundException if the order doesn't exist
     * @throws IllegalStateException if the status transition is invalid
     */
    @Transactional
    public Order updateOrderStatusEntity(Long orderId, OrderStatus status) throws OrderNotFoundException {
        if (orderId == null || status == null) {
            throw new IllegalArgumentException("Order ID and status cannot be null");
        }
        
        logger.info("Updating order {} to status: {}", orderId, status);
        
        // Get the order
        Order order = findOrderById(orderId);
        
        // Use state machine to change state
        boolean success = orderStateMachineService.changeState(order, status);
        
        if (!success) {
            logger.warn("Invalid state transition for order {}: {} -> {}", 
                    orderId, order.getOrderStatus(), status);
            throw new IllegalStateException(
                    "Invalid state transition: " + order.getOrderStatus() + " -> " + status);
        }
        
        // Update the order status
        order.setOrderStatus(status);
        Order updatedOrder = orderRepository.save(order);
        
        // Send notification about status change
        notificationService.sendStatusChangeNotification(updatedOrder);
        
        logger.info("Order {} status updated to: {}", orderId, status);
        
        return updatedOrder;
    }

    /**
     * Cancels an order if possible.
     *
     * @param orderId The ID of the order to cancel
     * @return true if the order was successfully cancelled
     * @throws OrderNotFoundException if the order doesn't exist
     * @throws IllegalStateException if the order cannot be cancelled
     */
    @Transactional
    public boolean cancelOrder(Long orderId) throws OrderNotFoundException {
        if (orderId == null) {
            throw new IllegalArgumentException("Order ID cannot be null");
        }
        
        logger.info("Cancelling order: {}", orderId);
        
        // Get the order
        Order order = findOrderById(orderId);
        
        // Check if order can be cancelled based on its current status
        if (order.getOrderStatus().isTerminal()) {
            logger.warn("Cannot cancel order {} in terminal state: {}", orderId, order.getOrderStatus());
            throw new IllegalStateException("Cannot cancel order in status: " + order.getOrderStatus());
        }
        
        // Use state machine to change state
        boolean success = orderStateMachineService.changeState(order, OrderStatus.CANCELLED);
        
        if (!success) {
            logger.warn("Failed to cancel order {}", orderId);
            throw new IllegalStateException("Failed to cancel order in status: " + order.getOrderStatus());
        }
        
        // Update the order status
        order.setOrderStatus(OrderStatus.CANCELLED);
        orderRepository.save(order);
        
        // Release reserved inventory
        inventoryService.releaseInventory(order);
        
        // Send cancellation notification
        notificationService.sendCancellationNotification(order);
        
        logger.info("Order {} cancelled successfully", orderId);
        
        return true;
    }

    /**
     * Retrieves all orders for a specific user.
     *
     * @param userId The ID of the user whose orders to retrieve
     * @return List of orders for the user as DTOs
     */
    @Transactional(readOnly = true)
    public List<OrderDto> getOrdersByUserId(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }
        
        logger.debug("Retrieving orders for user: {}", userId);
        
        List<Order> orders = orderRepository.findByUserId(userId);
        return orders.stream()
            .map(this::convertToDto)
            .collect(Collectors.toList());
    }

    /**
     * Processes an order through its workflow.
     * This method advances the order through its lifecycle based on business rules.
     *
     * @param orderId The ID of the order to process
     * @throws OrderNotFoundException if the order doesn't exist
     */
    @Transactional
    public void processOrder(Long orderId) throws OrderNotFoundException {
        if (orderId == null) {
            throw new IllegalArgumentException("Order ID cannot be null");
        }
        
        logger.info("Processing order: {}", orderId);
        
        // Get the order
        Order order = findOrderById(orderId);
        
        // Check if order can be processed based on its current status
        if (order.getOrderStatus() != OrderStatus.PENDING) {
            logger.warn("Order {} cannot be processed from status: {}", orderId, order.getOrderStatus());
            throw new IllegalStateException("Order must be in PENDING status to be processed");
        }
        
        // Process based on current state - this is a simplified version
        // In a real implementation, this might involve multiple steps and checks
        
        // 1. First transition to CONFIRMED
        boolean confirmed = orderStateMachineService.changeState(order, OrderStatus.CONFIRMED);
        if (!confirmed) {
            logger.error("Failed to confirm order {}", orderId);
            throw new IllegalStateException("Failed to confirm order");
        }
        order.setOrderStatus(OrderStatus.CONFIRMED);
        orderRepository.save(order);
        
        // 2. Then transition to PROCESSING
        // In a real app, this might be in a separate method or job
        boolean processing = orderStateMachineService.changeState(order, OrderStatus.PROCESSING);
        if (!processing) {
            logger.error("Failed to process order {}", orderId);
            throw new IllegalStateException("Failed to process order");
        }
        order.setOrderStatus(OrderStatus.PROCESSING);
        orderRepository.save(order);
        
        // Send processing notification
        notificationService.sendProcessingNotification(order);
        
        logger.info("Order {} processed successfully", orderId);
        
        // FIXME: In a real application, further processing would happen asynchronously
        // TODO: Implement event publishing for further processing stages
    }
    
    /**
     * Converts an Order entity to an OrderDto.
     *
     * @param order The Order entity to convert
     * @return OrderDto representation
     */
    private OrderDto convertToDto(Order order) {
        if (order == null) {
            return null;
        }
        
        OrderDto dto = new OrderDto();
        dto.setId(order.getOrderId());
        dto.setUserId(order.getUserId());
        dto.setOrderStatus(order.getOrderStatus());
        dto.setOrderDate(order.getOrderDate());
        dto.setTotalAmount(order.getTotalAmount());
        dto.setShippingAddress(order.getShippingAddress());
        
        // Convert order items to DTOs
        if (order.getOrderItems() != null) {
            for (OrderItem item : order.getOrderItems()) {
                OrderItemDto itemDto = new OrderItemDto();
                itemDto.setOrderItemId(item.getOrderItemId());
                itemDto.setProductId(item.getProductId());
                itemDto.setQuantity(item.getQuantity());
                itemDto.setUnitPrice(item.getUnitPrice());
                itemDto.setTotalPrice(item.getTotalPrice());
                
                // Get product name from product service if available
                try {
                    itemDto.setProductName(productService.getProductById(item.getProductId()).getName());
                } catch (Exception e) {
                    // If product name can't be retrieved, use placeholder
                    itemDto.setProductName("Product #" + item.getProductId());
                }
                
                dto.addOrderItem(itemDto);
            }
        }
        
        return dto;
    }
}