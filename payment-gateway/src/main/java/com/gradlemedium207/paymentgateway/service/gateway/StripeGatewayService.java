package com.gradlemedium207.paymentgateway.service.gateway;

import com.gradlemedium207.paymentgateway.dto.PaymentRequest;
import com.gradlemedium207.paymentgateway.dto.PaymentResponse;
import com.gradlemedium207.paymentgateway.dto.RefundRequest;
import com.gradlemedium207.paymentgateway.enums.PaymentMethodType;
import com.gradlemedium207.paymentgateway.enums.PaymentStatus;
import com.gradlemedium207.paymentgateway.exception.PaymentProcessingException;
import com.gradlemedium207.paymentgateway.service.PaymentGatewayService;
import com.gradlemedium207.paymentgateway.service.WebhookService;
import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.Charge;
import com.stripe.model.PaymentIntent;
import com.stripe.model.Refund;
import com.stripe.net.RequestOptions;
import com.stripe.param.ChargeCreateParams;
import com.stripe.param.PaymentIntentCreateParams;
import com.stripe.param.RefundCreateParams;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * Stripe payment gateway integration service handling Stripe-specific API calls and webhook processing.
 * This service implements the PaymentGatewayService interface to process payments through Stripe.
 * 
 * @see PaymentGatewayService
 * @see WebhookService
 */
@Service
public class StripeGatewayService implements PaymentGatewayService {
    
    private static final Logger logger = LoggerFactory.getLogger(StripeGatewayService.class);
    
    /**
     * Stripe API client for making API calls to Stripe
     */
    private final com.stripe.net.StripeClient stripeClient;
    
    /**
     * Service for handling webhook notifications from Stripe
     */
    private final WebhookService webhookService;
    
    /**
     * Stripe API key obtained from configuration
     */
    @Value("${payment.stripe.api.key}")
    private String stripeApiKey;
    
    /**
     * Stripe API version to use
     */
    @Value("${payment.stripe.api.version:2020-08-27}")
    private String stripeApiVersion;
    
    /**
     * Whether to use Stripe payment intents API instead of charges API
     */
    @Value("${payment.stripe.use.payment.intents:true}")
    private boolean usePaymentIntents;

    /**
     * Constructor for StripeGatewayService
     * 
     * @param stripeClient The Stripe API client
     * @param webhookService The webhook service for handling Stripe webhook events
     */
    @Autowired
    public StripeGatewayService(com.stripe.net.StripeClient stripeClient, WebhookService webhookService) {
        this.stripeClient = stripeClient;
        this.webhookService = webhookService;
    }
    
    /**
     * Initializes the Stripe API configuration after bean construction
     */
    @PostConstruct
    public void init() {
        Stripe.apiKey = stripeApiKey;
        Stripe.apiVersion = stripeApiVersion;
        logger.info("Stripe payment gateway initialized with API version {}", stripeApiVersion);
    }

    /**
     * Processes payment through Stripe using either Payment Intents API or Charges API
     * based on configuration.
     *
     * @param request The payment request containing payment details
     * @return PaymentResponse object with the transaction results
     * @throws PaymentProcessingException if payment processing fails
     */
    @Override
    public PaymentResponse processPayment(PaymentRequest request) {
        logger.debug("Processing payment through Stripe: {}", request);
        
        // Validate the payment request
        if (request == null || !request.isValid()) {
            logger.error("Invalid payment request: {}", request);
            throw new PaymentProcessingException("Invalid payment request");
        }
        
        try {
            // Convert amount to Stripe's smallest currency unit (cents)
            long amountInCents = convertToCents(request.getAmount());
            
            PaymentResponse response;
            
            if (usePaymentIntents) {
                // Use Payment Intents API (newer API, recommended by Stripe)
                response = processPaymentWithPaymentIntents(request, amountInCents);
            } else {
                // Use Charges API (legacy API)
                response = processPaymentWithCharges(request, amountInCents);
            }
            
            logger.info("Successfully processed payment: {} with status: {}", 
                     response.getPaymentId(), response.getStatus());
            return response;
            
        } catch (StripeException e) {
            logger.error("Stripe payment processing failed: {}", e.getMessage(), e);
            throw new PaymentProcessingException("Payment processing failed: " + e.getMessage(), e);
        } catch (Exception e) {
            logger.error("Unexpected error during Stripe payment processing: {}", e.getMessage(), e);
            throw new PaymentProcessingException("Unexpected error during payment processing", e);
        }
    }

    /**
     * Process payment using Stripe's newer Payment Intents API
     * 
     * @param request The payment request
     * @param amountInCents The amount in cents
     * @return PaymentResponse with the result
     * @throws StripeException If Stripe API call fails
     */
    private PaymentResponse processPaymentWithPaymentIntents(PaymentRequest request, long amountInCents) 
            throws StripeException {
        // Create payment intent parameters
        PaymentIntentCreateParams.Builder paramsBuilder = PaymentIntentCreateParams.builder()
                .setAmount(amountInCents)
                .setCurrency(request.getCurrency().name().toLowerCase())
                .setDescription(request.getDescription())
                .setConfirm(true)
                .setPaymentMethod(request.getPaymentMethodToken());
        
        // Set metadata including order ID
        Map<String, String> metadata = new HashMap<>();
        metadata.put("orderId", request.getOrderId().toString());
        if (request.getCustomerReference() != null) {
            metadata.put("customerReference", request.getCustomerReference());
        }
        paramsBuilder.putAllMetadata(metadata);
        
        // Create and confirm the payment intent
        PaymentIntent intent = PaymentIntent.create(paramsBuilder.build());
        
        // Handle payment intent status
        PaymentStatus paymentStatus;
        switch (intent.getStatus()) {
            case "succeeded":
                paymentStatus = PaymentStatus.CAPTURED;
                break;
            case "requires_action":
                paymentStatus = PaymentStatus.PENDING;
                break;
            case "requires_payment_method":
                paymentStatus = PaymentStatus.FAILED;
                break;
            default:
                paymentStatus = PaymentStatus.PENDING;
        }
        
        // Build the response
        PaymentResponse response = new PaymentResponse(
                request.getOrderId(),  // Using order ID as payment ID temporarily
                paymentStatus,
                intent.getId(),
                request.getAmount(),
                request.getCurrency().name()
        );
        
        // Add additional details if needed
        if (intent.getLastPaymentError() != null) {
            response.setErrorMessage(intent.getLastPaymentError().getMessage());
        }
        
        // Add client secret if authentication is required
        if ("requires_action".equals(intent.getStatus())) {
            response.setAdditionalDetails(intent.getClientSecret());
        }
        
        return response;
    }

    /**
     * Process payment using Stripe's legacy Charges API
     * 
     * @param request The payment request
     * @param amountInCents The amount in cents
     * @return PaymentResponse with the result
     * @throws StripeException If Stripe API call fails
     */
    private PaymentResponse processPaymentWithCharges(PaymentRequest request, long amountInCents) 
            throws StripeException {
        // Create charge parameters
        ChargeCreateParams.Builder paramsBuilder = ChargeCreateParams.builder()
                .setAmount(amountInCents)
                .setCurrency(request.getCurrency().name().toLowerCase())
                .setDescription(request.getDescription())
                .setSource(request.getPaymentMethodToken());
        
        // Set metadata including order ID
        Map<String, String> metadata = new HashMap<>();
        metadata.put("orderId", request.getOrderId().toString());
        if (request.getCustomerReference() != null) {
            metadata.put("customerReference", request.getCustomerReference());
        }
        paramsBuilder.putAllMetadata(metadata);
        
        // Execute the charge
        Charge charge = Charge.create(paramsBuilder.build());
        
        // Map Stripe status to our PaymentStatus enum
        PaymentStatus status = charge.getPaid() ? PaymentStatus.CAPTURED : PaymentStatus.FAILED;
        
        // Build response
        PaymentResponse response = new PaymentResponse(
                request.getOrderId(),  // Using order ID as payment ID temporarily
                status,
                charge.getId(),
                request.getAmount(),
                request.getCurrency().name()
        );
        
        // Add failure message if applicable
        if (charge.getFailureMessage() != null) {
            response.setErrorMessage(charge.getFailureMessage());
        }
        
        return response;
    }

    /**
     * Authorizes a payment without capturing the funds.
     *
     * @param request The payment request containing payment details
     * @return PaymentResponse object with the authorization results
     * @throws PaymentProcessingException if authorization fails
     */
    @Override
    public PaymentResponse authorizePayment(PaymentRequest request) {
        logger.debug("Authorizing payment through Stripe: {}", request);
        
        try {
            // Convert amount to Stripe's smallest currency unit (cents)
            long amountInCents = convertToCents(request.getAmount());
            
            if (usePaymentIntents) {
                // Create payment intent with capture method set to manual
                PaymentIntentCreateParams params = PaymentIntentCreateParams.builder()
                        .setAmount(amountInCents)
                        .setCurrency(request.getCurrency().name().toLowerCase())
                        .setDescription(request.getDescription())
                        .setCaptureMethod(PaymentIntentCreateParams.CaptureMethod.MANUAL)
                        .setConfirm(true)
                        .setPaymentMethod(request.getPaymentMethodToken())
                        .build();
                
                PaymentIntent intent = PaymentIntent.create(params);
                
                // Handle payment intent status
                PaymentStatus paymentStatus;
                switch (intent.getStatus()) {
                    case "requires_capture":
                        paymentStatus = PaymentStatus.AUTHORIZED;
                        break;
                    case "requires_action":
                        paymentStatus = PaymentStatus.PENDING;
                        break;
                    case "requires_payment_method":
                        paymentStatus = PaymentStatus.FAILED;
                        break;
                    default:
                        paymentStatus = PaymentStatus.PENDING;
                }
                
                return new PaymentResponse(
                        request.getOrderId(),
                        paymentStatus,
                        intent.getId(),
                        request.getAmount(),
                        request.getCurrency().name()
                );
            } else {
                // Using Charges API with capture=false for authorization only
                ChargeCreateParams params = ChargeCreateParams.builder()
                        .setAmount(amountInCents)
                        .setCurrency(request.getCurrency().name().toLowerCase())
                        .setDescription(request.getDescription())
                        .setSource(request.getPaymentMethodToken())
                        .setCapture(false)
                        .build();
                
                Charge charge = Charge.create(params);
                
                return new PaymentResponse(
                        request.getOrderId(),
                        PaymentStatus.AUTHORIZED,
                        charge.getId(),
                        request.getAmount(),
                        request.getCurrency().name()
                );
            }
        } catch (StripeException e) {
            logger.error("Stripe payment authorization failed: {}", e.getMessage(), e);
            throw new PaymentProcessingException("Payment authorization failed: " + e.getMessage(), e);
        }
    }

    /**
     * Captures previously authorized funds.
     *
     * @param authorizationId The ID of the previously authorized payment
     * @return PaymentResponse object with the capture results
     * @throws PaymentProcessingException if capture fails
     */
    @Override
    public PaymentResponse capturePayment(String authorizationId) {
        logger.debug("Capturing previously authorized payment: {}", authorizationId);
        
        try {
            if (usePaymentIntents) {
                // Capture a payment intent
                PaymentIntent intent = PaymentIntent.retrieve(authorizationId);
                intent = intent.capture();
                
                return new PaymentResponse(
                        null, // We don't have orderId here
                        "succeeded".equals(intent.getStatus()) ? PaymentStatus.CAPTURED : PaymentStatus.FAILED,
                        intent.getId(),
                        new BigDecimal(intent.getAmount()).divide(new BigDecimal(100)),
                        intent.getCurrency().toUpperCase()
                );
            } else {
                // Capture a charge
                Charge charge = Charge.retrieve(authorizationId);
                Map<String, Object> captureParams = new HashMap<>();
                charge = charge.capture(captureParams);
                
                return new PaymentResponse(
                        null, // We don't have orderId here
                        charge.getPaid() ? PaymentStatus.CAPTURED : PaymentStatus.FAILED,
                        charge.getId(),
                        new BigDecimal(charge.getAmount()).divide(new BigDecimal(100)),
                        charge.getCurrency().toUpperCase()
                );
            }
        } catch (StripeException e) {
            logger.error("Stripe payment capture failed: {}", e.getMessage(), e);
            throw new PaymentProcessingException("Payment capture failed: " + e.getMessage(), e);
        }
    }

    /**
     * Processes a refund request for a previously captured payment.
     *
     * @param refundRequest The refund request details
     * @return PaymentResponse object with the refund results
     * @throws PaymentProcessingException if refund fails
     */
    @Override
    public PaymentResponse processRefund(RefundRequest refundRequest) {
        logger.debug("Processing refund request: {}", refundRequest);
        
        try {
            // Convert amount to cents
            long amountInCents = convertToCents(refundRequest.getAmount());
            
            // Create refund parameters
            RefundCreateParams.Builder paramsBuilder = RefundCreateParams.builder()
                    .setCharge(refundRequest.getTransactionId())
                    .setAmount(amountInCents)
                    .setReason(mapRefundReason(refundRequest.getReason()));
            
            // Execute the refund
            Refund refund = Refund.create(paramsBuilder.build());
            
            // Build response
            PaymentResponse response = new PaymentResponse();
            response.setStatus(PaymentStatus.REFUNDED);
            response.setGatewayReferenceId(refund.getId());
            response.setAmount(refundRequest.getAmount());
            response.setCurrency(refundRequest.getCurrency().name());
            
            logger.info("Successfully processed refund: {}", refund.getId());
            return response;
            
        } catch (StripeException e) {
            logger.error("Stripe refund processing failed: {}", e.getMessage(), e);
            throw new PaymentProcessingException("Refund processing failed: " + e.getMessage(), e);
        }
    }

    /**
     * Maps the application refund reason to Stripe's refund reason
     *
     * @param reason The application refund reason
     * @return Stripe's refund reason enum value
     */
    private RefundCreateParams.Reason mapRefundReason(String reason) {
        if (reason == null) {
            return RefundCreateParams.Reason.REQUESTED_BY_CUSTOMER;
        }
        
        switch (reason.toLowerCase()) {
            case "duplicate":
                return RefundCreateParams.Reason.DUPLICATE;
            case "fraudulent":
                return RefundCreateParams.Reason.FRAUDULENT;
            default:
                return RefundCreateParams.Reason.REQUESTED_BY_CUSTOMER;
        }
    }

    /**
     * Voids (cancels) an authorized payment that hasn't been captured yet.
     *
     * @param authorizationId The ID of the payment authorization to void
     * @return PaymentResponse object with the void results
     * @throws PaymentProcessingException if voiding fails
     */
    @Override
    public PaymentResponse voidPayment(String authorizationId) {
        logger.debug("Voiding payment authorization: {}", authorizationId);
        
        try {
            if (usePaymentIntents) {
                // Cancel a payment intent
                PaymentIntent intent = PaymentIntent.retrieve(authorizationId);
                intent = intent.cancel();
                
                PaymentResponse response = new PaymentResponse();
                response.setStatus(PaymentStatus.VOIDED);
                response.setGatewayReferenceId(intent.getId());
                response.setAmount(new BigDecimal(intent.getAmount()).divide(new BigDecimal(100)));
                response.setCurrency(intent.getCurrency().toUpperCase());
                
                return response;
            } else {
                // For charges, we create a refund with the same amount to effectively void it
                Charge charge = Charge.retrieve(authorizationId);
                Refund refund = Refund.create(RefundCreateParams.builder()
                        .setCharge(authorizationId)
                        .build());
                
                PaymentResponse response = new PaymentResponse();
                response.setStatus(PaymentStatus.VOIDED);
                response.setGatewayReferenceId(refund.getId());
                response.setAmount(new BigDecimal(charge.getAmount()).divide(new BigDecimal(100)));
                response.setCurrency(charge.getCurrency().toUpperCase());
                
                return response;
            }
        } catch (StripeException e) {
            logger.error("Stripe void payment failed: {}", e.getMessage(), e);
            throw new PaymentProcessingException("Void payment failed: " + e.getMessage(), e);
        }
    }

    /**
     * Verifies the status of a payment with the payment gateway.
     *
     * @param paymentId The ID of the payment to verify
     * @return PaymentResponse object with current payment status
     * @throws PaymentProcessingException if verification fails
     */
    @Override
    public PaymentResponse verifyPayment(Long paymentId) {
        // For this implementation, we'll need the Stripe reference ID, not the internal payment ID
        // This is a limitation of the current interface design
        logger.warn("verifyPayment called with internal payment ID instead of Stripe reference ID: {}", paymentId);
        
        // In a real implementation, we would look up the Stripe reference ID from our database
        throw new PaymentProcessingException("Cannot verify payment with internal ID. Use gateway reference ID instead.");
    }

    /**
     * Verifies payment using Stripe reference ID
     * 
     * @param stripeReferenceId The Stripe reference ID
     * @return PaymentResponse with the current payment status
     */
    public PaymentResponse verifyPaymentByReferenceId(String stripeReferenceId) {
        logger.debug("Verifying payment with Stripe reference ID: {}", stripeReferenceId);
        
        try {
            if (stripeReferenceId.startsWith("pi_")) {
                // It's a Payment Intent
                PaymentIntent intent = PaymentIntent.retrieve(stripeReferenceId);
                
                PaymentStatus status;
                switch (intent.getStatus()) {
                    case "succeeded":
                        status = PaymentStatus.CAPTURED;
                        break;
                    case "requires_capture":
                        status = PaymentStatus.AUTHORIZED;
                        break;
                    case "canceled":
                        status = PaymentStatus.VOIDED;
                        break;
                    default:
                        status = PaymentStatus.PENDING;
                }
                
                PaymentResponse response = new PaymentResponse();
                response.setStatus(status);
                response.setGatewayReferenceId(intent.getId());
                response.setAmount(new BigDecimal(intent.getAmount()).divide(new BigDecimal(100)));
                response.setCurrency(intent.getCurrency().toUpperCase());
                
                return response;
            } else {
                // It's a Charge
                Charge charge = Charge.retrieve(stripeReferenceId);
                
                PaymentStatus status;
                if (charge.getRefunded()) {
                    status = PaymentStatus.REFUNDED;
                } else if (charge.getPaid()) {
                    status = PaymentStatus.CAPTURED;
                } else {
                    status = PaymentStatus.FAILED;
                }
                
                PaymentResponse response = new PaymentResponse();
                response.setStatus(status);
                response.setGatewayReferenceId(charge.getId());
                response.setAmount(new BigDecimal(charge.getAmount()).divide(new BigDecimal(100)));
                response.setCurrency(charge.getCurrency().toUpperCase());
                
                return response;
            }
        } catch (StripeException e) {
            logger.error("Stripe payment verification failed: {}", e.getMessage(), e);
            throw new PaymentProcessingException("Payment verification failed: " + e.getMessage(), e);
        }
    }

    /**
     * Checks if this payment gateway service supports a specific payment method type.
     *
     * @param paymentMethodTypeCode The payment method type code to check
     * @return true if supported, false otherwise
     */
    @Override
    public boolean supportsPaymentMethod(String paymentMethodTypeCode) {
        if (paymentMethodTypeCode == null) {
            return false;
        }
        
        try {
            PaymentMethodType type = PaymentMethodType.valueOf(paymentMethodTypeCode);
            // Stripe supports credit cards, debit cards, and many digital wallets
            return type == PaymentMethodType.CREDIT_CARD || 
                   type == PaymentMethodType.DEBIT_CARD || 
                   type == PaymentMethodType.DIGITAL_WALLET;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
    
    /**
     * Converts a BigDecimal amount to cents (Stripe's smallest currency unit)
     * 
     * @param amount The amount in dollars/euros/etc.
     * @return The amount in cents
     */
    private long convertToCents(BigDecimal amount) {
        if (amount == null) {
            return 0;
        }
        // Multiply by 100 and round to get cents
        return amount.multiply(new BigDecimal(100)).longValue();
    }
    
    /**
     * Creates RequestOptions with idempotency key to prevent duplicate charges
     * 
     * @param idempotencyKey A unique key for this request
     * @return RequestOptions configured with the idempotency key
     */
    private RequestOptions createIdempotentRequestOptions(String idempotencyKey) {
        return RequestOptions.builder()
                .setIdempotencyKey(idempotencyKey)
                .build();
    }
    
    /**
     * Handles a Stripe webhook event
     * 
     * @param eventJson The event JSON payload from Stripe
     * @param signatureHeader The signature header for verification
     * @return true if the event was processed successfully
     */
    public boolean handleWebhookEvent(String eventJson, String signatureHeader) {
        // This would be implemented to handle various webhook events from Stripe
        // For now, just delegate to the webhook service
        logger.debug("Received Stripe webhook event");
        
        // FIXME: Implement webhook handling with signature verification
        // TODO: Process different event types (payment_intent.succeeded, charge.refunded, etc.)
        
        return true;
    }
}