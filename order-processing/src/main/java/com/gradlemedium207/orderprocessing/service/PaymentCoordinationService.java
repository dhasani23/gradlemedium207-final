package com.gradlemedium207.orderprocessing.service;

import com.gradlemedium207.orderprocessing.dto.PaymentRequest;
import com.gradlemedium207.orderprocessing.enums.PaymentStatus;
import com.gradlemedium207.orderprocessing.model.Order;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Service coordinating payment operations with the payment gateway module.
 * This service acts as a bridge between the order processing module and the payment gateway,
 * handling payment initiation, verification, cancellation, and refunds.
 */
@Service
public class PaymentCoordinationService {

    private static final Logger logger = LoggerFactory.getLogger(PaymentCoordinationService.class);
    
    // Cache to store payment references by order ID
    private final Map<Long, String> orderPaymentCache = new ConcurrentHashMap<>();
    
    @Value("${payment.gateway.url:http://localhost:8080/api/payment}")
    private String paymentGatewayUrl;
    
    private final RestTemplate restTemplate;
    private final OrderService orderService;
    
    @Autowired
    public PaymentCoordinationService(RestTemplate restTemplate, OrderService orderService) {
        this.restTemplate = restTemplate;
        this.orderService = orderService;
    }
    
    /**
     * Helper method to update an order entity.
     *
     * @param order The order to update
     * @return The updated order
     */
    private Order updateOrderEntity(Order order) {
        if (order == null) {
            throw new IllegalArgumentException("Order cannot be null");
        }
        
        // Get the current state of the order from the repository
        Order currentOrder = orderService.findOrderById(order.getOrderId());
        
        // Update fields that can be modified by payment coordination
        currentOrder.setPaymentStatus(order.getPaymentStatus());
        
        // Other fields might need to be updated as well depending on your business logic
        
        // Save the updated order
        return orderService.updateOrderStatusEntity(currentOrder.getOrderId(), currentOrder.getOrderStatus());
    }
    /**
     * Initiates payment processing for an order.
     * This method creates a payment request and sends it to the payment gateway.
     *
     * @param order The order for which payment is being initiated
     * @return A payment ID reference if successful, null otherwise
     */
    public String initiatePayment(Order order) {
        if (order == null) {
            logger.error("Cannot initiate payment for null order");
            throw new IllegalArgumentException("Order cannot be null");
        }
        
        logger.info("Initiating payment for order: {}", order.getOrderId());
        
        try {
            // Create payment request for payment gateway
            PaymentRequest paymentRequest = buildPaymentRequest(order);
            
            // Call payment gateway service
            HttpHeaders headers = new HttpHeaders();
            headers.set("Content-Type", "application/json");
            headers.set("X-Transaction-Source", "order-processing");
            
            HttpEntity<PaymentRequest> requestEntity = new HttpEntity<>(paymentRequest, headers);
            
            ResponseEntity<Map> responseEntity = restTemplate.exchange(
                    paymentGatewayUrl + "/process", 
                    HttpMethod.POST,
                    requestEntity,
                    Map.class
            );
            
            if (responseEntity.getStatusCode().is2xxSuccessful() && responseEntity.getBody() != null) {
                String paymentId = (String) responseEntity.getBody().get("paymentId");
                
                // Cache the payment ID for this order
                if (paymentId != null) {
                    orderPaymentCache.put(order.getOrderId(), paymentId);
                    
                    // Update order with payment pending status
                    order.setPaymentStatus(PaymentStatus.PENDING);
                    updateOrderEntity(order);
                    
                    logger.info("Payment initiated successfully for order: {}, payment ID: {}", 
                            order.getOrderId(), paymentId);
                    return paymentId;
                }
            }
            
            logger.error("Failed to initiate payment for order: {}", order.getOrderId());
            return null;
            
        } catch (Exception e) {
            logger.error("Error initiating payment for order: " + order.getOrderId(), e);
            // FIXME: Implement proper retry mechanism for failed payment initiation
            return null;
        }
    }
    
    /**
     * Verifies the payment status for an order.
     * This method checks with the payment gateway if a payment has been completed.
     *
     * @param orderId The ID of the order
     * @param paymentId The payment reference ID returned from payment initiation
     * @return true if payment is verified successfully, false otherwise
     */
    public boolean verifyPayment(Long orderId, String paymentId) {
        if (orderId == null || paymentId == null) {
            logger.error("Cannot verify payment with null orderId or paymentId");
            return false;
        }
        
        logger.info("Verifying payment for order: {}, payment ID: {}", orderId, paymentId);
        
        try {
            ResponseEntity<Map> responseEntity = restTemplate.getForEntity(
                    paymentGatewayUrl + "/verify/{paymentId}",
                    Map.class,
                    paymentId
            );
            
            if (responseEntity.getStatusCode().is2xxSuccessful() && responseEntity.getBody() != null) {
                String status = (String) responseEntity.getBody().get("status");
                boolean isVerified = "COMPLETED".equalsIgnoreCase(status);
                
                if (isVerified) {
                    // Update order with payment completed status
                    Order order = orderService.findOrderById(orderId);
                    if (order != null) {
                        order.setPaymentStatus(PaymentStatus.COMPLETED);
                        updateOrderEntity(order);
                    }
                    
                    logger.info("Payment verified successfully for order: {}", orderId);
                } else {
                    logger.info("Payment verification failed for order: {}, status: {}", orderId, status);
                }
                
                return isVerified;
            }
            
            logger.error("Failed to verify payment for order: {}, payment ID: {}", orderId, paymentId);
            return false;
            
        } catch (Exception e) {
            logger.error("Error verifying payment for order: " + orderId, e);
            return false;
        }
    }
    
    /**
     * Cancels a payment for an order.
     * This method requests the payment gateway to cancel a pending payment.
     *
     * @param orderId The ID of the order
     * @param paymentId The payment reference ID to cancel
     * @return true if payment is cancelled successfully, false otherwise
     */
    public boolean cancelPayment(Long orderId, String paymentId) {
        if (orderId == null || paymentId == null) {
            logger.error("Cannot cancel payment with null orderId or paymentId");
            return false;
        }
        
        logger.info("Cancelling payment for order: {}, payment ID: {}", orderId, paymentId);
        
        try {
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("orderId", orderId);
            requestBody.put("reason", "Order cancelled");
            
            ResponseEntity<Map> responseEntity = restTemplate.postForEntity(
                    paymentGatewayUrl + "/cancel/{paymentId}",
                    requestBody,
                    Map.class,
                    paymentId
            );
            
            if (responseEntity.getStatusCode().is2xxSuccessful() && responseEntity.getBody() != null) {
                boolean isCancelled = Boolean.TRUE.equals(responseEntity.getBody().get("cancelled"));
                
                if (isCancelled) {
                    // Update order with payment cancelled status
                    Order order = orderService.findOrderById(orderId);
                    if (order != null) {
                        order.setPaymentStatus(PaymentStatus.CANCELLED);
                        updateOrderEntity(order);
                    }
                    
                    // Remove from cache
                    orderPaymentCache.remove(orderId);
                    
                    logger.info("Payment cancelled successfully for order: {}", orderId);
                } else {
                    logger.warn("Failed to cancel payment for order: {}", orderId);
                }
                
                return isCancelled;
            }
            
            logger.error("Failed to cancel payment for order: {}, payment ID: {}", orderId, paymentId);
            return false;
            
        } catch (Exception e) {
            logger.error("Error cancelling payment for order: " + orderId, e);
            return false;
        }
    }
    
    /**
     * Processes a refund for an order.
     * This method requests the payment gateway to refund a completed payment.
     *
     * @param orderId The ID of the order
     * @param amount The amount to refund
     * @return A refund reference ID if successful, null otherwise
     */
    public String processRefund(Long orderId, BigDecimal amount) {
        if (orderId == null || amount == null) {
            logger.error("Cannot process refund with null orderId or amount");
            return null;
        }
        
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            logger.error("Refund amount must be positive");
            throw new IllegalArgumentException("Refund amount must be positive");
        }
        
        logger.info("Processing refund for order: {}, amount: {}", orderId, amount);
        
        // Retrieve payment ID from cache or order
        String paymentId = orderPaymentCache.get(orderId);
        if (paymentId == null) {
            // If not in cache, try to load from order
            Order order = orderService.findOrderById(orderId);
            if (order != null) {
                // TODO: Implement retrieval of payment ID from order history if not in cache
                // For now this is a placeholder - in a real system you might store this in the order
                logger.warn("Payment ID not found in cache for order: {}", orderId);
                return null;
            }
        }
        
        try {
            Map<String, Object> refundRequest = new HashMap<>();
            refundRequest.put("paymentId", paymentId);
            refundRequest.put("amount", amount);
            refundRequest.put("orderId", orderId);
            refundRequest.put("reason", "Customer requested refund");
            
            ResponseEntity<Map> responseEntity = restTemplate.postForEntity(
                    paymentGatewayUrl + "/refund",
                    refundRequest,
                    Map.class
            );
            
            if (responseEntity.getStatusCode().is2xxSuccessful() && responseEntity.getBody() != null) {
                String refundId = (String) responseEntity.getBody().get("refundId");
                
                if (refundId != null) {
                    // Update order with refund status if full refund
                    Order order = orderService.findOrderById(orderId);
                    if (order != null && amount.compareTo(order.getTotalAmount()) >= 0) {
                        order.setPaymentStatus(PaymentStatus.REFUNDED);
                        updateOrderEntity(order);
                    }
                    
                    logger.info("Refund processed successfully for order: {}, refund ID: {}", 
                            orderId, refundId);
                    return refundId;
                }
            }
            
            logger.error("Failed to process refund for order: {}", orderId);
            return null;
            
        } catch (Exception e) {
            logger.error("Error processing refund for order: " + orderId, e);
            return null;
        }
    }
    
    /**
     * Builds a payment request object from an order.
     *
     * @param order The order to build a payment request for
     * @return A PaymentRequest object
     */
    private PaymentRequest buildPaymentRequest(Order order) {
        PaymentRequest request = new PaymentRequest();
        request.setOrderId(order.getOrderId());
        request.setAmount(order.getTotalAmount());
        request.setUserId(order.getUserId());
        // Additional payment details would be set here
        return request;
    }
}