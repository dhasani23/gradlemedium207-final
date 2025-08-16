package com.gradlemedium207.orderprocessing.service;

import com.gradlemedium207.common.util.EmailUtils;
import com.gradlemedium207.orderprocessing.enums.OrderStatus;
import com.gradlemedium207.orderprocessing.model.Order;
import com.gradlemedium207.orderprocessing.model.OrderItem;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service for sending order-related notifications to customers.
 * This service is responsible for all email communications related to order status changes,
 * confirmations, cancellations, shipping updates, and delivery notifications.
 */
@Service
public class NotificationService {

    private final EmailUtils emailUtils;

    @Value("${notification.sender.email:orders@gradlemedium207.com}")
    private String senderEmail;

    @Value("${notification.templates.order-confirmation:order-confirmation-template}")
    private String orderConfirmationTemplate;

    @Value("${notification.templates.status-update:status-update-template}")
    private String statusUpdateTemplate;

    @Value("${notification.templates.order-cancellation:order-cancellation-template}")
    private String orderCancellationTemplate;

    @Value("${notification.templates.shipping:shipping-notification-template}")
    private String shippingTemplate;

    @Value("${notification.templates.delivery:delivery-notification-template}")
    private String deliveryTemplate;

    /**
     * Constructs a new NotificationService with required dependencies
     *
     * @param emailUtils Utility for sending emails
     */
    @Autowired
    public NotificationService(EmailUtils emailUtils) {
        this.emailUtils = emailUtils;
    }

    /**
     * Sends an order confirmation notification to the customer after order is placed.
     * Includes order details, total amount, estimated delivery date, and order summary.
     *
     * @param order The order that was confirmed
     */
    public void sendOrderConfirmation(Order order) {
        if (order == null) {
            throw new IllegalArgumentException("Order cannot be null");
        }

        // Get customer email from order
        String customerEmail = getCustomerEmail(order);
        
        // Prepare template variables
        Map<String, Object> templateVariables = new HashMap<>();
        templateVariables.put("orderNumber", order.getOrderId());
        templateVariables.put("customerName", order.getUser() != null ? order.getUser().getName() : "Valued Customer");
        templateVariables.put("orderDate", order.getOrderDate());
        templateVariables.put("totalAmount", order.getTotalAmount());
        templateVariables.put("items", getOrderItemsSummary(order));
        templateVariables.put("shippingAddress", order.getShippingAddress());
        
        // Send email notification
        String subject = "Order Confirmation: #" + order.getOrderId();
        
        try {
            emailUtils.sendTemplateEmail(
                senderEmail,
                customerEmail,
                subject,
                orderConfirmationTemplate,
                templateVariables
            );
        } catch (Exception e) {
            // Log error but don't disrupt the order process
            // TODO: Add proper logging and notification retry mechanism
            System.err.println("Failed to send order confirmation email: " + e.getMessage());
        }
    }

    /**
     * Sends notification about order status changes to keep customer informed about order progress.
     * Includes previous and current status information and estimated next steps.
     *
     * @param order The order with updated status
     * @param previousStatus The previous status of the order
     */
    public void sendOrderStatusUpdate(Order order, OrderStatus previousStatus) {
        if (order == null) {
            throw new IllegalArgumentException("Order cannot be null");
        }
        if (previousStatus == null) {
            throw new IllegalArgumentException("Previous status cannot be null");
        }
        
        // Skip notification if status hasn't changed
        if (previousStatus == order.getOrderStatus()) {
            return;
        }

        // Get customer email from order
        String customerEmail = getCustomerEmail(order);
        
        // Prepare template variables
        Map<String, Object> templateVariables = new HashMap<>();
        templateVariables.put("orderNumber", order.getOrderId());
        templateVariables.put("customerName", order.getUser() != null ? order.getUser().getName() : "Valued Customer");
        templateVariables.put("previousStatus", previousStatus.getDisplayName());
        templateVariables.put("currentStatus", order.getOrderStatus().getDisplayName());
        templateVariables.put("orderDate", order.getOrderDate());
        
        // Add next steps information based on current status
        templateVariables.put("nextSteps", getNextStepsForStatus(order.getOrderStatus()));
        
        // Send email notification
        String subject = "Order #" + order.getOrderId() + " Status Update: " + order.getOrderStatus().getDisplayName();
        
        try {
            emailUtils.sendTemplateEmail(
                senderEmail,
                customerEmail,
                subject,
                statusUpdateTemplate,
                templateVariables
            );
        } catch (Exception e) {
            // FIXME: Implement proper error handling and retry mechanism
            System.err.println("Failed to send status update email: " + e.getMessage());
        }
    }

    /**
     * Sends notification about order cancellation with reason and refund information if applicable.
     *
     * @param order The cancelled order
     */
    public void sendOrderCancellation(Order order) {
        if (order == null) {
            throw new IllegalArgumentException("Order cannot be null");
        }

        // Verify the order is actually cancelled
        if (order.getOrderStatus() != OrderStatus.CANCELLED) {
            // FIXME: Should we change the status or just log a warning?
            System.err.println("Warning: sendOrderCancellation called for non-cancelled order #" + order.getOrderId());
        }

        // Get customer email from order
        String customerEmail = getCustomerEmail(order);
        
        // Prepare template variables
        Map<String, Object> templateVariables = new HashMap<>();
        templateVariables.put("orderNumber", order.getOrderId());
        templateVariables.put("customerName", order.getUser() != null ? order.getUser().getName() : "Valued Customer");
        templateVariables.put("orderDate", order.getOrderDate());
        templateVariables.put("totalAmount", order.getTotalAmount());
        templateVariables.put("items", getOrderItemsSummary(order));
        
        // Add refund information
        // TODO: Get actual refund information from payment service
        templateVariables.put("refundInformation", "Your payment will be refunded to your original payment method within 3-5 business days.");
        
        // Send email notification
        String subject = "Order #" + order.getOrderId() + " Has Been Cancelled";
        
        try {
            emailUtils.sendTemplateEmail(
                senderEmail,
                customerEmail,
                subject,
                orderCancellationTemplate,
                templateVariables
            );
        } catch (Exception e) {
            System.err.println("Failed to send cancellation email: " + e.getMessage());
        }
    }

    /**
     * Sends shipping notification with tracking information when order has been shipped.
     * Includes carrier information, tracking number, and estimated delivery date.
     *
     * @param order The shipped order
     * @param trackingNumber The shipping tracking number
     */
    public void sendShippingNotification(Order order, String trackingNumber) {
        if (order == null) {
            throw new IllegalArgumentException("Order cannot be null");
        }
        if (trackingNumber == null || trackingNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Tracking number cannot be null or empty");
        }

        // Get customer email from order
        String customerEmail = getCustomerEmail(order);
        
        // Prepare template variables
        Map<String, Object> templateVariables = new HashMap<>();
        templateVariables.put("orderNumber", order.getOrderId());
        templateVariables.put("customerName", order.getUser() != null ? order.getUser().getName() : "Valued Customer");
        templateVariables.put("shippingAddress", order.getShippingAddress());
        templateVariables.put("trackingNumber", trackingNumber);
        
        // TODO: Get carrier information and estimated delivery date from shipping service
        templateVariables.put("carrier", "Standard Shipping");
        templateVariables.put("estimatedDeliveryDate", "3-5 business days");
        
        // Tracking URL (this would be carrier-specific in a real implementation)
        templateVariables.put("trackingUrl", "https://tracking.gradlemedium207.com?number=" + trackingNumber);
        
        // Send email notification
        String subject = "Your Order #" + order.getOrderId() + " Has Been Shipped";
        
        try {
            emailUtils.sendTemplateEmail(
                senderEmail,
                customerEmail,
                subject,
                shippingTemplate,
                templateVariables
            );
        } catch (Exception e) {
            // Log error but don't disrupt the process
            System.err.println("Failed to send shipping notification email: " + e.getMessage());
        }
    }

    /**
     * Sends notification about order status changes.
     * This is a convenience method that calls sendOrderStatusUpdate with null as the previous status.
     * 
     * @param order The order with updated status
     */
    public void sendStatusChangeNotification(Order order) {
        // Use the current status minus 1 step as the previous status (simplified approach)
        OrderStatus previousStatus = getPreviousOrderStatus(order.getOrderStatus());
        sendOrderStatusUpdate(order, previousStatus);
    }
    
    /**
     * Helper method to determine a reasonable previous status based on current status.
     * 
     * @param currentStatus The current order status
     * @return A reasonable previous status
     */
    private OrderStatus getPreviousOrderStatus(OrderStatus currentStatus) {
        switch(currentStatus) {
            case CONFIRMED: return OrderStatus.PENDING;
            case PROCESSING: return OrderStatus.CONFIRMED;
            case SHIPPED: return OrderStatus.PROCESSING;
            case DELIVERED: return OrderStatus.SHIPPED;
            case RETURNED: return OrderStatus.DELIVERED;
            case CANCELLED: 
                // For cancelled, we don't know exactly from which state it was cancelled
                // So we default to PROCESSING as a reasonable guess
                return OrderStatus.PROCESSING;
            default: return OrderStatus.PENDING;
        }
    }
    
    /**
     * Sends cancellation notification.
     * This is an alias for sendOrderCancellation for API consistency.
     * 
     * @param order The cancelled order
     */
    public void sendCancellationNotification(Order order) {
        sendOrderCancellation(order);
    }
    
    /**
     * Sends processing notification for an order.
     * 
     * @param order The order being processed
     */
    public void sendProcessingNotification(Order order) {
        if (order == null) {
            throw new IllegalArgumentException("Order cannot be null");
        }

        // Get customer email from order
        String customerEmail = getCustomerEmail(order);
        
        // Prepare template variables
        Map<String, Object> templateVariables = new HashMap<>();
        templateVariables.put("orderNumber", order.getOrderId());
        templateVariables.put("customerName", order.getUser() != null ? order.getUser().getName() : "Valued Customer");
        templateVariables.put("orderStatus", order.getOrderStatus().getDisplayName());
        templateVariables.put("orderDate", order.getOrderDate());
        templateVariables.put("nextSteps", "Your order is now being processed and will be shipped soon.");
        
        // Send email notification
        String subject = "Your Order #" + order.getOrderId() + " Is Being Processed";
        
        try {
            // Use the status update template for processing notifications
            emailUtils.sendTemplateEmail(
                senderEmail,
                customerEmail,
                subject,
                statusUpdateTemplate,
                templateVariables
            );
        } catch (Exception e) {
            System.err.println("Failed to send processing notification email: " + e.getMessage());
        }
    }
    public void sendDeliveryNotification(Order order) {
        if (order == null) {
            throw new IllegalArgumentException("Order cannot be null");
        }

        // Verify the order is actually delivered
        if (order.getOrderStatus() != OrderStatus.DELIVERED) {
            // TODO: Consider if we should update the status or log a warning
            System.err.println("Warning: sendDeliveryNotification called for non-delivered order #" + order.getOrderId());
        }

        // Get customer email from order
        String customerEmail = getCustomerEmail(order);
        
        // Prepare template variables
        Map<String, Object> templateVariables = new HashMap<>();
        templateVariables.put("orderNumber", order.getOrderId());
        templateVariables.put("customerName", order.getUser() != null ? order.getUser().getName() : "Valued Customer");
        templateVariables.put("deliveryDate", java.time.LocalDateTime.now());
        templateVariables.put("items", getOrderItemsSummary(order));
        
        // Add feedback and product review links
        // TODO: Generate actual feedback and review links
        templateVariables.put("feedbackUrl", "https://feedback.gradlemedium207.com?order=" + order.getOrderId());
        templateVariables.put("reviewUrl", "https://review.gradlemedium207.com?order=" + order.getOrderId());
        
        // Send email notification
        String subject = "Your Order #" + order.getOrderId() + " Has Been Delivered";
        
        try {
            emailUtils.sendTemplateEmail(
                senderEmail,
                customerEmail,
                subject,
                deliveryTemplate,
                templateVariables
            );
        } catch (Exception e) {
            System.err.println("Failed to send delivery notification email: " + e.getMessage());
        }
    }

    /**
     * Helper method to extract customer email from order.
     * In a real implementation, this would get the email from the user object.
     * 
     * @param order The order containing customer information
     * @return The customer's email address
     */
    private String getCustomerEmail(Order order) {
        // FIXME: In a real implementation, get the email from user object
        // This is a temporary implementation that would be updated when User model is available
        if (order.getUser() != null) {
            // Assuming User has getEmail() method
            return order.getUser().getEmail(); 
        }
        
        // Fallback to a derived email from userId (temporary solution)
        return "customer-" + order.getUserId() + "@example.com";
    }

    /**
     * Helper method to generate a summary of order items for email templates.
     * 
     * @param order The order containing items
     * @return A formatted summary of order items
     */
    private String getOrderItemsSummary(Order order) {
        if (order.getOrderItems() == null || order.getOrderItems().isEmpty()) {
            return "No items";
        }
        
        // Create a summary of items (in a real implementation, this might be more structured)
        return order.getOrderItems().stream()
            .map(item -> formatOrderItem(item))
            .collect(Collectors.joining("\n"));
    }
    
    /**
     * Formats an order item for display in email notifications.
     * 
     * @param item The order item to format
     * @return A formatted string representing the order item
     */
    private String formatOrderItem(OrderItem item) {
        // In a real implementation, this would format the item with product name, quantity, price, etc.
        return item.getQuantity() + "x " + 
               (item.getProductName() != null ? item.getProductName() : "Product") + 
               " - " + item.getSubtotal();
    }
    
    /**
     * Helper method to provide next steps guidance based on order status.
     * 
     * @param status The current order status
     * @return A message describing next steps
     */
    private String getNextStepsForStatus(OrderStatus status) {
        switch (status) {
            case PENDING:
                return "We are processing your order. You will receive a confirmation once approved.";
            case CONFIRMED:
                return "Your order has been confirmed. It will be processed soon.";
            case PROCESSING:
                return "Your order is being prepared for shipping.";
            case SHIPPED:
                return "Your order is on its way! You can track your shipment using the provided tracking number.";
            case DELIVERED:
                return "Your order has been delivered. We hope you enjoy your purchase!";
            case CANCELLED:
                return "Your order has been cancelled. Please contact customer service if you have any questions.";
            case RETURNED:
                return "Your return is being processed. You will receive a refund notification soon.";
            default:
                return "Thank you for your order. Please contact customer service if you have any questions.";
        }
    }
}