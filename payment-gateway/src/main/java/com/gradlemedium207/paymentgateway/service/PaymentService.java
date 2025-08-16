package com.gradlemedium207.paymentgateway.service;

import com.gradlemedium207.paymentgateway.dto.PaymentRequest;
import com.gradlemedium207.paymentgateway.dto.PaymentResponse;
import com.gradlemedium207.paymentgateway.dto.RefundRequest;
import com.gradlemedium207.paymentgateway.enums.PaymentGatewayType;
import com.gradlemedium207.paymentgateway.enums.PaymentStatus;
import com.gradlemedium207.paymentgateway.model.Payment;
import com.gradlemedium207.paymentgateway.repository.PaymentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Main service implementation for payment processing orchestration and business logic.
 * This service acts as the central coordinator for payment operations, routing payment
 * requests to appropriate gateway implementations and handling the payment lifecycle.
 * 
 * The service is responsible for:
 * - Payment request validation and normalization
 * - Payment gateway selection based on payment method
 * - Payment data persistence
 * - Transaction auditing
 * - Error handling and recovery
 * 
 * @author Payment Gateway Team
 * @version 1.0
 */
@Service
public class PaymentService implements PaymentGatewayService {
    
    private static final Logger logger = LoggerFactory.getLogger(PaymentService.class);
    
    private final PaymentRepository paymentRepository;
    private final PaymentAuditService auditService;
    private final Map<PaymentGatewayType, PaymentGatewayService> gatewayServices;
    
    /**
     * Constructs a PaymentService with the required dependencies
     *
     * @param paymentRepository Repository for payment data operations
     * @param auditService Service for payment audit logging
     * @param stripeGatewayService The Stripe payment gateway implementation
     * @param payPalGatewayService The PayPal payment gateway implementation
     */
    @Autowired
    public PaymentService(
            PaymentRepository paymentRepository,
            PaymentAuditService auditService,
            PaymentGatewayService stripeGatewayService,
            PaymentGatewayService payPalGatewayService) {
        this.paymentRepository = paymentRepository;
        this.auditService = auditService;
        
        // Initialize the gateway services map
        this.gatewayServices = new HashMap<>();
        // Register available gateway services
        // Note: In a real implementation, we might use qualifiers or a more dynamic approach
        this.gatewayServices.put(PaymentGatewayType.STRIPE, stripeGatewayService);
        this.gatewayServices.put(PaymentGatewayType.PAYPAL, payPalGatewayService);
    }

    /**
     * Orchestrates payment processing with the appropriate gateway based on the payment method.
     * This method performs the following steps:
     * 1. Validates the payment request
     * 2. Selects the appropriate payment gateway
     * 3. Creates and persists a payment record
     * 4. Processes the payment through the selected gateway
     * 5. Updates the payment record with the result
     * 6. Records the transaction in the audit log
     *
     * @param request The payment request containing payment details
     * @return PaymentResponse object with the transaction results
     * @throws IllegalArgumentException if the request is invalid
     * @throws UnsupportedOperationException if no suitable gateway is found
     */
    @Override
    @Transactional
    public PaymentResponse processPayment(PaymentRequest request) {
        logger.info("Processing payment for order ID: {}", request.getOrderId());
        
        // Validate the request
        if (request == null || !request.isValid()) {
            logger.error("Invalid payment request");
            throw new IllegalArgumentException("Invalid payment request");
        }
        
        // Create and persist initial payment record
        Payment payment = createInitialPaymentRecord(request);
        
        try {
            // Select appropriate gateway based on payment method
            PaymentGatewayType gatewayType = determineGatewayType(request);
            PaymentGatewayService gateway = gatewayServices.get(gatewayType);
            
            if (gateway == null) {
                String errorMessage = "No payment gateway available for the requested payment method";
                logger.error(errorMessage);
                updatePaymentAsFailed(payment, errorMessage);
                return PaymentResponse.createFailedResponse(payment.getId(), errorMessage);
            }
            
            // Log gateway selection
            auditService.logPaymentEvent(payment.getId(), "Selected gateway: " + gatewayType);
            
            // Process payment through the selected gateway
            PaymentResponse response = gateway.processPayment(request);
            
            // Update payment record with gateway response
            updatePaymentWithResponse(payment, response);
            
            // Audit the payment result
            auditService.logPaymentEvent(
                    payment.getId(),
                    "Payment processed with status: " + response.getStatus(),
                    response.isSuccessful() ? "SUCCESS" : "FAILURE"
            );
            
            return response;
            
        } catch (Exception e) {
            logger.error("Error processing payment", e);
            String errorMessage = "Payment processing failed: " + e.getMessage();
            updatePaymentAsFailed(payment, errorMessage);
            auditService.logPaymentEvent(payment.getId(), errorMessage, "ERROR");
            return PaymentResponse.createFailedResponse(payment.getId(), errorMessage);
        }
    }
    
    /**
     * Creates and persists the initial payment record with PENDING status
     *
     * @param request The payment request
     * @return The persisted Payment entity
     */
    private Payment createInitialPaymentRecord(PaymentRequest request) {
        Payment payment = new Payment();
        payment.setOrderId(request.getOrderId());
        payment.setAmount(request.getAmount());
        payment.setCurrency(request.getCurrency());
        payment.setStatus(PaymentStatus.PENDING);
        payment.setPaymentDate(new Date());
        payment.setDescription(request.getDescription());
        
        // Save the initial record
        payment = paymentRepository.save(payment);
        
        // Log the payment initiation
        auditService.logPaymentEvent(payment.getId(), "Payment initiated");
        
        return payment;
    }
    
    /**
     * Updates the payment record with the gateway response data
     *
     * @param payment The payment entity to update
     * @param response The payment response from the gateway
     * @return The updated Payment entity
     */
    private Payment updatePaymentWithResponse(Payment payment, PaymentResponse response) {
        payment.setStatus(response.getStatus());
        payment.setGatewayTransactionId(response.getGatewayReferenceId());
        
        if (!response.isSuccessful() && response.getErrorMessage() != null) {
            payment.setErrorMessage(response.getErrorMessage());
        }
        
        return paymentRepository.save(payment);
    }
    
    /**
     * Updates the payment record as failed with the given error message
     *
     * @param payment The payment entity to update
     * @param errorMessage The error message
     * @return The updated Payment entity
     */
    private Payment updatePaymentAsFailed(Payment payment, String errorMessage) {
        payment.setStatus(PaymentStatus.FAILED);
        payment.setErrorMessage(errorMessage);
        return paymentRepository.save(payment);
    }
    
    /**
     * Determines the appropriate payment gateway type based on the payment request
     *
     * @param request The payment request
     * @return The selected PaymentGatewayType
     */
    private PaymentGatewayType determineGatewayType(PaymentRequest request) {
        // This is a simplified implementation - in a real system, this would involve
        // more complex logic based on payment method, country, currency, etc.
        switch (request.getPaymentMethodType()) {
            case CREDIT_CARD:
            case DEBIT_CARD:
                return PaymentGatewayType.STRIPE;
            case DIGITAL_WALLET:
                return PaymentGatewayType.PAYPAL;
            default:
                // Default to Stripe for other payment methods
                return PaymentGatewayType.STRIPE;
        }
    }

    /**
     * Authorizes a payment without capturing the funds.
     * Delegates to the appropriate gateway implementation.
     *
     * @param request The payment request containing payment details
     * @return PaymentResponse object with the authorization results
     */
    @Override
    @Transactional
    public PaymentResponse authorizePayment(PaymentRequest request) {
        logger.info("Authorizing payment for order ID: {}", request.getOrderId());
        
        if (!request.isValid()) {
            return PaymentResponse.createFailedResponse(null, "Invalid payment request");
        }
        
        try {
            PaymentGatewayType gatewayType = determineGatewayType(request);
            PaymentGatewayService gateway = gatewayServices.get(gatewayType);
            
            if (gateway == null) {
                return PaymentResponse.createFailedResponse(null, 
                        "No payment gateway available for the requested payment method");
            }
            
            return gateway.authorizePayment(request);
            
        } catch (Exception e) {
            logger.error("Error authorizing payment", e);
            return PaymentResponse.createFailedResponse(null, "Authorization failed: " + e.getMessage());
        }
    }

    /**
     * Captures previously authorized funds.
     * Delegates to the appropriate gateway implementation.
     *
     * @param authorizationId The ID of the previously authorized payment
     * @return PaymentResponse object with the capture results
     */
    @Override
    @Transactional
    public PaymentResponse capturePayment(String authorizationId) {
        logger.info("Capturing payment with authorization ID: {}", authorizationId);
        
        // TODO: Determine which gateway to use based on the stored payment record
        // For now, we'll try all registered gateways
        for (PaymentGatewayService gateway : gatewayServices.values()) {
            try {
                PaymentResponse response = gateway.capturePayment(authorizationId);
                if (response.isSuccessful()) {
                    return response;
                }
            } catch (Exception e) {
                logger.debug("Gateway couldn't process capture for {}", authorizationId, e);
            }
        }
        
        return PaymentResponse.createFailedResponse(null, "No gateway could capture this authorization");
    }

    /**
     * Processes a refund request for a previously captured payment.
     * This is a simplified implementation that needs to be expanded.
     *
     * @param refundRequest The refund request details
     * @return PaymentResponse object with the refund results
     */
    @Override
    @Transactional
    public PaymentResponse processRefund(RefundRequest refundRequest) {
        // FIXME: Implement refund processing logic
        throw new UnsupportedOperationException("Refund processing not implemented yet");
    }

    /**
     * Voids (cancels) an authorized payment that hasn't been captured yet.
     * This is a simplified implementation that needs to be expanded.
     *
     * @param authorizationId The ID of the payment authorization to void
     * @return PaymentResponse object with the void results
     */
    @Override
    @Transactional
    public PaymentResponse voidPayment(String authorizationId) {
        // TODO: Implement void payment logic
        throw new UnsupportedOperationException("Void payment not implemented yet");
    }

    /**
     * Verifies the status of a payment with the payment gateway.
     *
     * @param paymentId The ID of the payment to verify
     * @return PaymentResponse object with current payment status
     */
    @Override
    public PaymentResponse verifyPayment(Long paymentId) {
        logger.info("Verifying payment status for payment ID: {}", paymentId);
        
        Payment payment = paymentRepository.findById(paymentId);
        if (payment == null) {
            throw new IllegalArgumentException("Payment not found: " + paymentId);
        }
        
        // If payment doesn't have a gateway transaction ID, it can't be verified
        if (payment.getGatewayTransactionId() == null) {
            return PaymentResponse.createFailedResponse(paymentId, "Payment has no gateway reference");
        }
        
        // TODO: Determine which gateway to use based on the stored payment record
        // This is a simplified implementation
        
        return new PaymentResponse(paymentId, payment.getStatus(), 
                payment.getGatewayTransactionId(), payment.getAmount(), payment.getCurrency());
    }

    /**
     * Checks if this payment gateway service supports a specific payment method type.
     * The PaymentService supports all payment methods handled by its gateway implementations.
     *
     * @param paymentMethodTypeCode The payment method type code to check
     * @return true if supported, false otherwise
     */
    @Override
    public boolean supportsPaymentMethod(String paymentMethodTypeCode) {
        // As an orchestrator, this service supports all payment methods
        // that can be handled by at least one of the registered gateway services
        for (PaymentGatewayService gateway : gatewayServices.values()) {
            if (gateway.supportsPaymentMethod(paymentMethodTypeCode)) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * Retrieves payment history for a given order ID.
     *
     * @param orderId The order ID
     * @return List of Payment entities associated with the order
     */
    public List<Payment> getPaymentHistoryByOrderId(Long orderId) {
        return paymentRepository.findByOrderId(orderId);
    }
    
    /**
     * Retrieves payments requiring reconciliation (e.g., stuck in PENDING state).
     *
     * @param daysOld Number of days to look back for pending payments
     * @return List of payments needing reconciliation
     */
    public List<Payment> getPaymentsNeedingReconciliation(int daysOld) {
        // Calculate cutoff date (e.g., payments older than X days)
        Date cutoffDate = new Date(System.currentTimeMillis() - (daysOld * 24 * 60 * 60 * 1000L));
        return paymentRepository.findPaymentsNeedingReconciliation(cutoffDate);
    }
}