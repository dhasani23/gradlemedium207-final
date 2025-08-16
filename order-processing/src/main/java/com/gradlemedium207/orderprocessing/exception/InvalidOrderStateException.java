package com.gradlemedium207.orderprocessing.exception;

import com.gradlemedium207.orderprocessing.enums.OrderStatus;

/**
 * Exception thrown when an invalid order state transition is attempted.
 * 
 * This exception is thrown when the system attempts to transition an order
 * from its current state to a state that is not allowed according to the
 * order state machine rules.
 * 
 * @author gradlemedium207
 * @version 1.0
 */
public class InvalidOrderStateException extends OrderProcessingException {

    private static final long serialVersionUID = 1L;
    
    /**
     * ID of the order with invalid state
     */
    private final Long orderId;
    
    /**
     * Current state of the order
     */
    private final OrderStatus currentState;
    
    /**
     * State that was attempted to transition to
     */
    private final OrderStatus attemptedState;
    
    /**
     * Constructs a new InvalidOrderStateException with the specified order state details.
     * 
     * @param orderId ID of the order with invalid state
     * @param currentState Current state of the order
     * @param attemptedState State that was attempted to transition to
     */
    public InvalidOrderStateException(Long orderId, OrderStatus currentState, OrderStatus attemptedState) {
        super(String.format("Invalid state transition for order %d: cannot move from %s to %s", 
                orderId, currentState.getDisplayName(), attemptedState.getDisplayName()));
        this.orderId = orderId;
        this.currentState = currentState;
        this.attemptedState = attemptedState;
        
        // Set an error code for this specific type of exception
        setErrorCode("ORD-STATE-001");
    }
    
    /**
     * Constructs a new InvalidOrderStateException with a custom message and state details.
     * 
     * @param message Custom error message
     * @param orderId ID of the order with invalid state
     * @param currentState Current state of the order
     * @param attemptedState State that was attempted to transition to
     */
    public InvalidOrderStateException(String message, Long orderId, OrderStatus currentState, OrderStatus attemptedState) {
        super(message);
        this.orderId = orderId;
        this.currentState = currentState;
        this.attemptedState = attemptedState;
        
        // Set an error code for this specific type of exception
        setErrorCode("ORD-STATE-001");
    }
    
    /**
     * Returns the ID of the order with invalid state.
     * 
     * @return The order ID
     */
    public Long getOrderId() {
        return orderId;
    }
    
    /**
     * Returns the current state of the order.
     * 
     * @return The current order state
     */
    public OrderStatus getCurrentState() {
        return currentState;
    }
    
    /**
     * Returns the state that was attempted to transition to.
     * 
     * @return The attempted order state
     */
    public OrderStatus getAttemptedState() {
        return attemptedState;
    }
    
    /**
     * Returns a detailed message about the invalid state transition.
     * 
     * @return A string containing order ID and states information
     */
    @Override
    public String toString() {
        return String.format("InvalidOrderStateException [orderId=%d, currentState=%s, attemptedState=%s, errorCode=%s]", 
                orderId, currentState, attemptedState, getErrorCode());
    }
    
    // TODO: Add method to determine if the transition is possible by checking specific business rules
    
    // FIXME: Consider adding a reference to the OrderStateMachineService to validate transitions
}