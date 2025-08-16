package com.gradlemedium207.paymentgateway.dto;

import com.gradlemedium207.paymentgateway.enums.PaymentGatewayType;

/**
 * Data transfer object for processing webhook notifications from payment providers.
 * 
 * This class serves as a base class for webhook payloads received from different payment
 * gateways. It contains common fields and methods that are relevant across all webhook
 * notifications, regardless of their source gateway.
 * 
 * Webhook notifications are used by payment providers to communicate asynchronous events
 * like successful payments, failed charges, refunds, disputes, etc.
 * 
 * @author GradleMedium207
 * @version 1.0
 */
public class WebhookPayload {
    
    /**
     * The payment gateway that sent this webhook notification.
     * This field helps in routing the webhook payload to the appropriate handler.
     */
    private PaymentGatewayType gatewayType;
    
    /**
     * Default constructor.
     */
    public WebhookPayload() {
        // Default constructor required for deserialization
    }
    
    /**
     * Constructor with payment gateway type.
     * 
     * @param gatewayType the type of payment gateway that sent the webhook
     */
    public WebhookPayload(PaymentGatewayType gatewayType) {
        this.gatewayType = gatewayType;
    }
    
    /**
     * Returns the payment gateway type that sent this webhook notification.
     * 
     * @return the payment gateway type
     */
    public PaymentGatewayType getGatewayType() {
        return gatewayType;
    }
    
    /**
     * Sets the payment gateway type that sent this webhook notification.
     * 
     * @param gatewayType the payment gateway type to set
     */
    public void setGatewayType(PaymentGatewayType gatewayType) {
        this.gatewayType = gatewayType;
    }
    
    /**
     * Returns a string representation of the webhook payload.
     * 
     * @return a string representation of this object
     */
    @Override
    public String toString() {
        return "WebhookPayload{" +
               "gatewayType=" + gatewayType +
               '}';
    }
    
    // TODO: Add common webhook validation methods that can be used across providers
    
    // TODO: Consider adding a map for raw webhook data that could be provider-specific
    
    // FIXME: Current design might need extension to handle provider-specific webhook formats
}