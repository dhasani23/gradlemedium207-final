package com.gradlemedium207.paymentgateway.service;

import com.gradlemedium207.paymentgateway.dto.PaymentRequest;
import com.gradlemedium207.paymentgateway.dto.PaymentResponse;
import com.gradlemedium207.paymentgateway.dto.RefundRequest;

/**
 * Core service interface for payment processing operations including authorization,
 * capture, and refunds. This interface defines the contract for all payment gateway
 * implementations, allowing the system to work with multiple payment providers.
 * 
 * Implementations of this interface should handle:
 * - Payment authorization and capture
 * - Payment verification
 * - Refund processing
 * - Handling payment failures and retries
 * - Transaction logging and reporting
 * 
 * @author Payment Gateway Team
 * @version 1.0
 */
public interface PaymentGatewayService {
    
    /**
     * Processes a payment request by authorizing and capturing funds from the specified
     * payment method. This method handles the entire payment flow including:
     * - Validating the payment request
     * - Authorizing the payment with the gateway
     * - Capturing the authorized funds
     * - Recording transaction details
     * - Handling failures and exceptions
     *
     * @param request The payment request containing payment details
     * @return PaymentResponse object with the transaction results
     * @throws com.gradlemedium207.paymentgateway.exception.PaymentProcessingException if payment processing fails
     */
    PaymentResponse processPayment(PaymentRequest request);
    
    /**
     * Authorizes a payment without capturing the funds. This creates a hold on the funds
     * that can be captured later.
     *
     * @param request The payment request containing payment details
     * @return PaymentResponse object with the authorization results
     * @throws com.gradlemedium207.paymentgateway.exception.PaymentProcessingException if authorization fails
     */
    PaymentResponse authorizePayment(PaymentRequest request);
    
    /**
     * Captures previously authorized funds. This should be called after a successful
     * authorization to complete the payment.
     *
     * @param authorizationId The ID of the previously authorized payment
     * @return PaymentResponse object with the capture results
     * @throws com.gradlemedium207.paymentgateway.exception.PaymentProcessingException if capture fails
     */
    PaymentResponse capturePayment(String authorizationId);
    
    /**
     * Processes a refund request for a previously captured payment. This can be a full or
     * partial refund depending on the request parameters.
     *
     * @param refundRequest The refund request details
     * @return PaymentResponse object with the refund results
     * @throws com.gradlemedium207.paymentgateway.exception.PaymentProcessingException if refund fails
     */
    PaymentResponse processRefund(RefundRequest refundRequest);
    
    /**
     * Voids (cancels) an authorized payment that hasn't been captured yet.
     *
     * @param authorizationId The ID of the payment authorization to void
     * @return PaymentResponse object with the void results
     * @throws com.gradlemedium207.paymentgateway.exception.PaymentProcessingException if voiding fails
     */
    PaymentResponse voidPayment(String authorizationId);
    
    /**
     * Verifies the status of a payment with the payment gateway.
     *
     * @param paymentId The ID of the payment to verify
     * @return PaymentResponse object with current payment status
     * @throws com.gradlemedium207.paymentgateway.exception.PaymentProcessingException if verification fails
     */
    PaymentResponse verifyPayment(Long paymentId);
    
    /**
     * Checks if this payment gateway service supports a specific payment method type.
     *
     * @param paymentMethodTypeCode The payment method type code to check
     * @return true if supported, false otherwise
     */
    boolean supportsPaymentMethod(String paymentMethodTypeCode);
}