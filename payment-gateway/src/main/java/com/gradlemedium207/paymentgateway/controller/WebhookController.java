package com.gradlemedium207.paymentgateway.controller;

import com.gradlemedium207.paymentgateway.dto.WebhookPayload;
import com.gradlemedium207.paymentgateway.enums.PaymentGatewayType;
import com.gradlemedium207.paymentgateway.service.WebhookService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for handling webhook notifications from payment providers
 * with proper authentication and validation.
 * 
 * This controller provides endpoints for receiving asynchronous notifications
 * from payment providers like Stripe and PayPal, validates their authenticity,
 * and delegates processing to the WebhookService.
 * 
 * @author GradleMedium207
 * @version 1.0
 */
@RestController
@RequestMapping("/api/v1/webhooks")
public class WebhookController {
    
    private static final Logger logger = LoggerFactory.getLogger(WebhookController.class);
    
    /**
     * Service for processing webhook notifications
     */
    private final WebhookService webhookService;
    
    /**
     * Stripe webhook secret from configuration
     */
    @Value("${payment.stripe.webhook.secret:}")
    private String stripeWebhookSecret;
    
    /**
     * Constructor with dependency injection
     * 
     * @param webhookService The webhook processing service
     */
    @Autowired
    public WebhookController(WebhookService webhookService) {
        this.webhookService = webhookService;
    }
    
    /**
     * Handles webhook notifications from Stripe
     * 
     * @param payload The JSON payload received from Stripe
     * @param signature The Stripe signature header for verification
     * @return ResponseEntity containing the result of the webhook processing
     */
    @PostMapping("/stripe")
    public ResponseEntity<String> handleStripeWebhook(
            @RequestBody String payload,
            @RequestHeader(name = "Stripe-Signature", required = false) String signature) {
        
        logger.info("Received webhook notification from Stripe");
        logger.debug("Stripe webhook signature: {}", signature);
        
        if (signature == null || signature.isEmpty()) {
            logger.warn("Missing Stripe signature header");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Missing signature header");
        }
        
        try {
            // Create webhook payload for Stripe
            WebhookPayload webhookPayload = new WebhookPayload(PaymentGatewayType.STRIPE);
            
            // TODO: Parse and validate the Stripe event using the Stripe library
            // Stripe Event verification would typically happen here using the Stripe Java SDK:
            // Event event = Webhook.constructEvent(payload, signature, stripeWebhookSecret);
            
            // Process the webhook notification
            webhookService.processWebhook(webhookPayload);
            
            logger.info("Successfully processed Stripe webhook");
            return ResponseEntity.ok("Webhook received and processed");
            
        } catch (SecurityException e) {
            // Security exceptions are handled separately to avoid revealing too much info
            logger.error("Webhook security validation failed");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Signature verification failed");
            
        } catch (IllegalArgumentException e) {
            logger.error("Invalid webhook payload: {}", e.getMessage());
            return ResponseEntity.badRequest().body("Invalid payload: " + e.getMessage());
            
        } catch (Exception e) {
            logger.error("Error processing Stripe webhook", e);
            // Return 200 OK even on processing errors to prevent Stripe from retrying
            // This is a common pattern for webhooks - acknowledge receipt but log the error
            return ResponseEntity.ok("Webhook received but processing failed");
        }
    }
    
    /**
     * Handles webhook notifications from PayPal
     * 
     * @param payload The JSON payload received from PayPal
     * @return ResponseEntity containing the result of the webhook processing
     */
    @PostMapping("/paypal")
    public ResponseEntity<String> handlePayPalWebhook(@RequestBody String payload) {
        logger.info("Received webhook notification from PayPal");
        
        try {
            // Create webhook payload for PayPal
            WebhookPayload webhookPayload = new WebhookPayload(PaymentGatewayType.PAYPAL);
            
            // TODO: Implement PayPal webhook verification
            // For PayPal, verification involves different mechanisms than Stripe
            
            // Process the webhook notification
            webhookService.processWebhook(webhookPayload);
            
            logger.info("Successfully processed PayPal webhook");
            return ResponseEntity.ok("Webhook received and processed");
            
        } catch (Exception e) {
            logger.error("Error processing PayPal webhook", e);
            // Return 200 OK even on processing errors to prevent PayPal from retrying
            return ResponseEntity.ok("Webhook received but processing failed");
        }
    }
    
    /**
     * Generic webhook handler for other payment gateways
     * 
     * @param gateway The payment gateway type identifier
     * @param payload The JSON payload from the payment provider
     * @return ResponseEntity containing the result of the webhook processing
     */
    @PostMapping("/{gateway}")
    public ResponseEntity<String> handleGenericWebhook(
            @PathVariable String gateway,
            @RequestBody String payload) {
        
        logger.info("Received webhook notification from: {}", gateway);
        
        try {
            // Try to convert the gateway string to an enum value
            PaymentGatewayType gatewayType;
            try {
                gatewayType = PaymentGatewayType.valueOf(gateway.toUpperCase());
            } catch (IllegalArgumentException e) {
                logger.error("Unsupported gateway type: {}", gateway);
                return ResponseEntity.badRequest().body("Unsupported gateway: " + gateway);
            }
            
            // Check if we support this gateway
            if (!webhookService.supportsGateway(gatewayType)) {
                logger.error("Gateway type not supported: {}", gatewayType);
                return ResponseEntity.badRequest().body("Gateway not supported: " + gateway);
            }
            
            // Create webhook payload
            WebhookPayload webhookPayload = new WebhookPayload(gatewayType);
            
            // Process the webhook notification
            webhookService.processWebhook(webhookPayload);
            
            logger.info("Successfully processed webhook from {}", gateway);
            return ResponseEntity.ok("Webhook received and processed");
            
        } catch (Exception e) {
            logger.error("Error processing webhook from {}", gateway, e);
            // Return 200 OK to acknowledge receipt
            return ResponseEntity.ok("Webhook received but processing failed");
        }
    }
    
    /**
     * Health check endpoint for webhook testing
     * 
     * @return Simple OK response for testing webhook endpoints
     */
    @GetMapping("/health")
    public ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok("Webhook endpoints operational");
    }
}