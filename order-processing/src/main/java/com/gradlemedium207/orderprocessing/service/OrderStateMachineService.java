package com.gradlemedium207.orderprocessing.service;

import com.gradlemedium207.orderprocessing.enums.OrderStatus;
import com.gradlemedium207.orderprocessing.model.Order;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.statemachine.StateMachine;
import org.springframework.statemachine.config.StateMachineFactory;
import org.springframework.statemachine.state.State;
import org.springframework.statemachine.support.DefaultStateMachineContext;
import org.springframework.statemachine.support.StateMachineInterceptorAdapter;
import org.springframework.statemachine.transition.Transition;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

/**
 * Service managing order state transitions using Spring State Machine.
 * This service handles the state transitions for orders in a controlled way,
 * ensuring that only valid transitions are allowed.
 * 
 * @author gradlemedium207
 */
@Service
public class OrderStateMachineService {
    private static final Logger logger = Logger.getLogger(OrderStateMachineService.class.getName());
    
    // Key is order ID, value is state machine
    private final Map<Long, StateMachine<OrderStatus, String>> orderStateMachines = new HashMap<>();
    
    private static final String ORDER_ID_HEADER = "orderId";
    
    @Autowired
    private StateMachineFactory<OrderStatus, String> stateMachineFactory;
    
    /**
     * Transitions an order to the target status if the transition is valid.
     * 
     * @param order the order to transition
     * @param targetStatus the target status to transition to
     * @return true if the transition was successful, false otherwise
     */
    public boolean transitionOrderState(Order order, OrderStatus targetStatus) {
        if (order == null) {
            logger.warning("Cannot transition state for null order");
            return false;
        }
        
        if (targetStatus == null) {
            logger.warning("Cannot transition to null state for order ID " + order.getOrderId());
            return false;
        }
        
        OrderStatus currentStatus = order.getOrderStatus();
        if (currentStatus == targetStatus) {
            logger.info("Order ID " + order.getOrderId() + " is already in status " + targetStatus);
            return true; // Already in the target state
        }
        
        // Check if transition is valid
        if (!isValidTransition(currentStatus, targetStatus)) {
            logger.warning("Invalid transition from " + currentStatus + " to " + targetStatus + 
                    " for order ID " + order.getOrderId());
            return false;
        }
        
        // Get or create a state machine for this order
        StateMachine<OrderStatus, String> stateMachine = getStateMachineForOrder(order);
        
        try {
            // Build event message with order ID
            Message<String> message = MessageBuilder
                    .withPayload(targetStatus.name())
                    .setHeader(ORDER_ID_HEADER, order.getOrderId())
                    .build();
            
            // Send event to state machine
            boolean accepted = stateMachine.sendEvent(message);
            
            if (accepted) {
                // Update order status in the database entity
                order.setOrderStatus(targetStatus);
                logger.info("Order ID " + order.getOrderId() + " transitioned from " + 
                        currentStatus + " to " + targetStatus);
                return true;
            } else {
                logger.warning("State machine rejected transition to " + targetStatus + 
                        " for order ID " + order.getOrderId());
                return false;
            }
        } catch (Exception e) {
            logger.severe("Error transitioning order ID " + order.getOrderId() + 
                    " to status " + targetStatus + ": " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Checks if the transition from current status to target status is valid.
     * 
     * @param currentStatus the current status of the order
     * @param targetStatus the target status to transition to
     * @return true if the transition is valid, false otherwise
     */
    public boolean isValidTransition(OrderStatus currentStatus, OrderStatus targetStatus) {
        if (currentStatus == null || targetStatus == null) {
            return false;
        }
        
        // Terminal states cannot transition to any other state
        if (currentStatus.isTerminal()) {
            return false;
        }
        
        // Simple validation logic - this would be replaced by proper state machine rules
        // but we include it here for validation without creating a state machine instance
        switch (currentStatus) {
            case PENDING:
                return targetStatus == OrderStatus.CONFIRMED || targetStatus == OrderStatus.CANCELLED;
            case CONFIRMED:
                return targetStatus == OrderStatus.PROCESSING || targetStatus == OrderStatus.CANCELLED;
            case PROCESSING:
                return targetStatus == OrderStatus.SHIPPED || targetStatus == OrderStatus.CANCELLED;
            case SHIPPED:
                return targetStatus == OrderStatus.DELIVERED || targetStatus == OrderStatus.RETURNED;
            case DELIVERED:
                return targetStatus == OrderStatus.RETURNED;
            default:
                return false;
        }
    }
    
    /**
     * Returns a list of valid next states from the current status.
     * 
     * @param currentStatus the current status of the order
     * @return a list of valid order statuses that can be transitioned to from the current status
     */
    public List<OrderStatus> getValidTransitions(OrderStatus currentStatus) {
        List<OrderStatus> validTransitions = new ArrayList<>();
        
        if (currentStatus == null || currentStatus.isTerminal()) {
            return validTransitions; // Empty list for null or terminal states
        }
        
        // Check each possible status and add valid ones to the list
        for (OrderStatus targetStatus : OrderStatus.values()) {
            if (isValidTransition(currentStatus, targetStatus)) {
                validTransitions.add(targetStatus);
            }
        }
        
        return validTransitions;
    }
    
    /**
     * Initializes the state machine with the given initial status.
     * 
     * @param initialStatus the initial status of the order
     */
    public void initializeStateMachine(OrderStatus initialStatus) {
        if (initialStatus == null) {
            initialStatus = OrderStatus.PENDING; // Default initial state
        }
        
        // Create a new state machine instance
        StateMachine<OrderStatus, String> stateMachine = stateMachineFactory.getStateMachine();
        
        // Stop the state machine if it's running
        stateMachine.stop();
        
        // Reset state machine to the initial status
        final OrderStatus finalInitialStatus = initialStatus;
        stateMachine.getStateMachineAccessor()
                .doWithAllRegions(accessor -> 
                        accessor.resetStateMachine(new DefaultStateMachineContext<>(
                                finalInitialStatus, null, null, null)));
        
        // Start the state machine
        stateMachine.start();
        
        logger.info("Initialized state machine with status: " + initialStatus);
        
        // FIXME: This method initializes a state machine but doesn't store it anywhere
        // It should be associated with an order ID or returned to the caller
    }
    
    /**
     * Gets or creates a state machine for the given order.
     * 
     * @param order the order to get a state machine for
     * @return a state machine configured for the order's current status
     */
    private StateMachine<OrderStatus, String> getStateMachineForOrder(Order order) {
        Long orderId = order.getOrderId();
        
        // Check if we already have a state machine for this order
        if (orderStateMachines.containsKey(orderId)) {
            return orderStateMachines.get(orderId);
        }
        
        // Create a new state machine for this order
        StateMachine<OrderStatus, String> stateMachine = stateMachineFactory.getStateMachine(String.valueOf(orderId));
        
        // Stop it for configuration
        stateMachine.stop();
        
        // Add an interceptor to persist state changes
        stateMachine.getStateMachineAccessor().doWithAllRegions(accessor -> {
            accessor.addStateMachineInterceptor(new StateMachineInterceptorAdapter<OrderStatus, String>() {
                @Override
                public void preStateChange(State<OrderStatus, String> state, Message<String> message, 
                        Transition<OrderStatus, String> transition, StateMachine<OrderStatus, String> stateMachine) {
                    // This would typically call a repository to update the order status in the database
                    logger.info("Pre-state change for order ID " + orderId + ": " + state.getId());
                }
                
                @Override
                public void postStateChange(State<OrderStatus, String> state, Message<String> message, 
                        Transition<OrderStatus, String> transition, StateMachine<OrderStatus, String> stateMachine) {
                    // Log the state change completion
                    logger.info("Order ID " + orderId + " state changed to: " + state.getId());
                }
            });
            
            // Reset the state machine to the order's current status
            accessor.resetStateMachine(new DefaultStateMachineContext<>(
                    order.getOrderStatus(), null, null, null));
        });
        
        // Start the state machine
        stateMachine.start();
        
        // Store it for future use
        orderStateMachines.put(orderId, stateMachine);
        
        return stateMachine;
    }
    
    /**
     * Initializes a state machine for the given order.
     * This is typically called when an order is first created.
     * 
     * @param order the order to initialize a state machine for
     */
    public void initializeStateMachine(Order order) {
        if (order == null) {
            logger.warning("Cannot initialize state machine for null order");
            return;
        }
        
        Long orderId = order.getOrderId();
        OrderStatus initialStatus = order.getOrderStatus();
        if (initialStatus == null) {
            initialStatus = OrderStatus.PENDING; // Default initial state
            order.setOrderStatus(initialStatus);
        }
        
        // Create a new state machine for this order
        StateMachine<OrderStatus, String> stateMachine = getStateMachineForOrder(order);
        logger.info("Initialized state machine for order ID " + orderId + " with status: " + initialStatus);
    }
    
    /**
     * Changes the state of an order's state machine to the target state if valid.
     * 
     * @param order the order to change state for
     * @param targetStatus the target status to change to
     * @return true if the state change was successful, false otherwise
     */
    public boolean changeState(Order order, OrderStatus targetStatus) {
        return transitionOrderState(order, targetStatus);
    }
    public void releaseStateMachine(Long orderId) {
        if (orderId == null) {
            return;
        }
        
        StateMachine<OrderStatus, String> stateMachine = orderStateMachines.remove(orderId);
        if (stateMachine != null) {
            stateMachine.stop();
            logger.info("Released state machine for order ID " + orderId);
        }
    }
    
    // TODO: Add method to handle batch status updates for multiple orders
    // TODO: Implement persistent state machine that survives application restarts
}