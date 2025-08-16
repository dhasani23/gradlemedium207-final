package com.gradlemedium207.paymentgateway.controller;

import com.gradlemedium207.paymentgateway.dto.PaymentRequest;
import com.gradlemedium207.paymentgateway.dto.PaymentResponse;
import com.gradlemedium207.paymentgateway.dto.RefundRequest;
import com.gradlemedium207.paymentgateway.service.PaymentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * REST controller for payment processing endpoints including payment creation, status checks, and refunds.
 * This controller handles all payment-related API requests and delegates business logic to the PaymentService.
 * 
 * @author Payment Gateway Team
 * @version 1.0
 */
@RestController
@RequestMapping("/api/v1/payments")
public class PaymentController {
    
    private static final Logger logger = LoggerFactory.getLogger(PaymentController.class);
    
    /**
     * Payment processing service that handles the business logic for payment operations
     */
    private final PaymentService paymentService;
    
    /**
     * Constructor-based dependency injection
     * 
     * @param paymentService The payment service to be used
     */
    @Autowired
    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }
    
    /**
     * REST endpoint for processing payments
     * 
     * @param request The payment request containing payment details
     * @return ResponseEntity containing PaymentResponse with the result of the payment operation
     */
    @PostMapping
    public ResponseEntity<PaymentResponse> processPayment(@Valid @RequestBody PaymentRequest request) {
        logger.info("Payment request received for order: {}", request.getOrderId());
        
        try {
            if (!request.isValid()) {
                logger.warn("Invalid payment request received: {}", request);
                return ResponseEntity.badRequest().build();
            }
            
            PaymentResponse response = paymentService.processPayment(request);
            
            if (response.isSuccessful()) {
                logger.info("Payment processed successfully for order: {}", request.getOrderId());
                return ResponseEntity.ok(response);
            } else {
                logger.warn("Payment processing failed for order: {}, reason: {}", 
                        request.getOrderId(), response.getErrorMessage());
                return ResponseEntity.status(HttpStatus.PAYMENT_REQUIRED).body(response);
            }
        } catch (Exception e) {
            logger.error("Error while processing payment for order: {}", request.getOrderId(), e);
            PaymentResponse errorResponse = PaymentResponse.createFailedResponse(
                    null, "Payment processing error: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
    
    /**
     * REST endpoint for authorizing payments without immediate capture
     * 
     * @param request The payment request containing payment details
     * @return ResponseEntity containing PaymentResponse with the authorization result
     */
    @PostMapping("/authorize")
    public ResponseEntity<PaymentResponse> authorizePayment(@Valid @RequestBody PaymentRequest request) {
        logger.info("Payment authorization request received for order: {}", request.getOrderId());
        
        try {
            PaymentResponse response = paymentService.authorizePayment(request);
            
            if (response.isSuccessful() || response.getStatus().name().equals("AUTHORIZED")) {
                logger.info("Payment authorized successfully for order: {}", request.getOrderId());
                return ResponseEntity.ok(response);
            } else {
                logger.warn("Payment authorization failed for order: {}, reason: {}", 
                        request.getOrderId(), response.getErrorMessage());
                return ResponseEntity.status(HttpStatus.PAYMENT_REQUIRED).body(response);
            }
        } catch (Exception e) {
            logger.error("Error while authorizing payment for order: {}", request.getOrderId(), e);
            PaymentResponse errorResponse = PaymentResponse.createFailedResponse(
                    null, "Payment authorization error: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
    
    /**
     * REST endpoint for capturing previously authorized payments
     * 
     * @param authorizationId The ID of the authorization to capture
     * @return ResponseEntity containing PaymentResponse with the capture result
     */
    @PostMapping("/capture/{authorizationId}")
    public ResponseEntity<PaymentResponse> capturePayment(@PathVariable String authorizationId) {
        logger.info("Payment capture request received for authorization: {}", authorizationId);
        
        try {
            PaymentResponse response = paymentService.capturePayment(authorizationId);
            
            if (response.isSuccessful()) {
                logger.info("Payment captured successfully for authorization: {}", authorizationId);
                return ResponseEntity.ok(response);
            } else {
                logger.warn("Payment capture failed for authorization: {}, reason: {}", 
                        authorizationId, response.getErrorMessage());
                return ResponseEntity.status(HttpStatus.PAYMENT_REQUIRED).body(response);
            }
        } catch (Exception e) {
            logger.error("Error while capturing payment for authorization: {}", authorizationId, e);
            PaymentResponse errorResponse = PaymentResponse.createFailedResponse(
                    null, "Payment capture error: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
    
    /**
     * REST endpoint for processing payment refunds
     * 
     * @param refundRequest The refund request containing refund details
     * @return ResponseEntity containing PaymentResponse with the refund result
     */
    @PostMapping("/refund")
    public ResponseEntity<PaymentResponse> refundPayment(@Valid @RequestBody RefundRequest refundRequest) {
        logger.info("Refund request received for payment: {}", refundRequest.getPaymentId());
        
        try {
            // FIXME: Implement refund processing once available in service layer
            // Currently, the service throws UnsupportedOperationException
            return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
            
            // Once implemented, replace with:
            // PaymentResponse response = paymentService.processRefund(refundRequest);
            // return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error while processing refund for payment: {}", refundRequest.getPaymentId(), e);
            PaymentResponse errorResponse = PaymentResponse.createFailedResponse(
                    refundRequest.getPaymentId(), "Refund processing error: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
    
    /**
     * REST endpoint for voiding authorized payments
     * 
     * @param authorizationId The ID of the authorization to void
     * @return ResponseEntity containing PaymentResponse with the void result
     */
    @PostMapping("/void/{authorizationId}")
    public ResponseEntity<PaymentResponse> voidPayment(@PathVariable String authorizationId) {
        logger.info("Void request received for authorization: {}", authorizationId);
        
        try {
            // TODO: Implement void processing once available in service layer
            // Currently, the service throws UnsupportedOperationException
            return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
            
            // Once implemented, replace with:
            // PaymentResponse response = paymentService.voidPayment(authorizationId);
            // return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error while voiding authorization: {}", authorizationId, e);
            PaymentResponse errorResponse = PaymentResponse.createFailedResponse(
                    null, "Void processing error: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
    
    /**
     * REST endpoint for verifying payment status
     * 
     * @param paymentId The ID of the payment to verify
     * @return ResponseEntity containing PaymentResponse with the current payment status
     */
    @GetMapping("/{paymentId}")
    public ResponseEntity<PaymentResponse> verifyPaymentStatus(@PathVariable Long paymentId) {
        logger.info("Payment status verification requested for payment: {}", paymentId);
        
        try {
            PaymentResponse response = paymentService.verifyPayment(paymentId);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            logger.warn("Payment not found: {}", paymentId);
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            logger.error("Error while verifying payment status for payment: {}", paymentId, e);
            PaymentResponse errorResponse = PaymentResponse.createFailedResponse(
                    paymentId, "Payment verification error: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
}