package com.gradlemedium207.orderprocessing.listener;

import com.gradlemedium207.orderprocessing.event.InventoryReservedEvent;
import com.gradlemedium207.orderprocessing.service.OrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Event listener for handling inventory-related events.
 * This class processes events related to inventory reservations, releases, and expirations.
 * It coordinates with the order service to ensure proper order status updates based on inventory events.
 */
@Component
public class InventoryEventListener {

    private static final Logger logger = LoggerFactory.getLogger(InventoryEventListener.class);

    private final OrderService orderService;

    /**
     * Constructs a new InventoryEventListener with necessary dependencies.
     *
     * @param orderService Service for order operations
     */
    @Autowired
    public InventoryEventListener(OrderService orderService) {
        this.orderService = orderService;
        logger.info("InventoryEventListener initialized");
    }

    /**
     * Handles inventory reservation events.
     * When inventory is successfully reserved for an order, this method is called
     * to update the order status and perform any necessary follow-up actions.
     *
     * @param event The inventory reservation event containing reservation details
     */
    @EventListener
    @Async
    @Transactional
    public void handleInventoryReserved(InventoryReservedEvent event) {
        if (event == null) {
            logger.error("Received null InventoryReservedEvent");
            return;
        }

        logger.info("Processing inventory reservation for order: {}, reservation ID: {}", 
                event.getOrderId(), event.getReservationId());
        
        try {
            // Check if the reservation has already expired
            if (event.isExpired()) {
                logger.warn("Received already expired inventory reservation for order: {}", event.getOrderId());
                handleInventoryExpired(event.getReservationId());
                return;
            }

            // TODO: Update order with reservation information
            // orderService.updateOrderReservationDetails(event.getOrderId(), event.getReservationId());
            
            // Validate and log reservation details
            logger.info("Inventory reserved for order: {}, {} products, expires in {} seconds", 
                    event.getOrderId(), event.getProductIds().size(), event.getSecondsUntilExpiration());
            
            // FIXME: Schedule expiration check based on event.getExpirationTime()
            // This would typically be handled by a scheduled task or message queue with delay
        } catch (Exception e) {
            logger.error("Error processing inventory reservation for order: {}", event.getOrderId(), e);
            // Consider implementing a retry mechanism or dead-letter queue for failed events
        }
    }

    /**
     * Handles inventory release events.
     * Called when inventory previously reserved for an order needs to be released,
     * typically due to order cancellation or timeout.
     *
     * @param orderId The ID of the order for which inventory should be released
     */
    @EventListener
    @Async
    @Transactional
    public void handleInventoryReleased(Long orderId) {
        if (orderId == null) {
            logger.error("Received null orderId for inventory release event");
            return;
        }

        logger.info("Processing inventory release for order: {}", orderId);
        
        try {
            // This would typically involve updating the order status or
            // handling any follow-up actions after inventory release
            
            // Check if order exists
            try {
                // Retrieve order to verify it exists
                orderService.getOrderById(orderId);
                logger.info("Inventory successfully released for order: {}", orderId);
                
                // Update order metadata or status as needed
                // This might involve adding a note or updating a timestamp
                
            } catch (Exception e) {
                logger.warn("Failed to process inventory release for order: {} - {}", 
                        orderId, e.getMessage());
            }
        } catch (Exception e) {
            logger.error("Error handling inventory release for order: {}", orderId, e);
        }
    }

    /**
     * Handles expired inventory reservations.
     * This is called when a reservation has timed out without being confirmed.
     *
     * @param reservationId The ID of the reservation that has expired
     */
    @EventListener
    @Async
    @Transactional
    public void handleInventoryExpired(String reservationId) {
        if (reservationId == null || reservationId.isEmpty()) {
            logger.error("Received null or empty reservationId for inventory expiration event");
            return;
        }

        logger.info("Processing expired inventory reservation: {}", reservationId);
        
        try {
            // TODO: Find the order associated with this reservation
            // Long orderId = orderService.findOrderByReservationId(reservationId);
            
            // For now, we'll log the expiration but in a real system,
            // we would need to look up the order by reservation ID
            logger.warn("Inventory reservation expired: {}", reservationId);
            
            // FIXME: Implement reservation lookup and order status update
            // If we find the associated order, we might need to:
            // 1. Update its status (e.g., to CANCELLED_INVENTORY_EXPIRED)
            // 2. Notify the customer
            // 3. Release any other resources held by the order
            
        } catch (Exception e) {
            logger.error("Error handling expired inventory reservation: {}", reservationId, e);
        }
    }
}