package com.gradlemedium207.paymentgateway.dto;

import java.math.BigDecimal;
import java.util.Objects;

import com.gradlemedium207.paymentgateway.enums.CurrencyType;
import com.gradlemedium207.paymentgateway.enums.PaymentMethodType;

/**
 * Data transfer object for payment processing requests.
 * Contains all necessary information to process a payment including amount,
 * currency, payment method, and order reference.
 * 
 * @author Payment Gateway Team
 * @version 1.0
 */
public class PaymentRequest {
    
    private Long orderId;
    private BigDecimal amount;
    private CurrencyType currency;
    private PaymentMethodType paymentMethodType;
    private String paymentMethodToken;
    private String customerReference;
    private String description;
    private boolean savePaymentMethod;
    
    /**
     * Default constructor
     */
    public PaymentRequest() {
        // Default constructor required for serialization/deserialization
    }
    
    /**
     * Constructor with essential parameters
     * 
     * @param orderId The order ID for this payment
     * @param amount The payment amount
     * @param currency The currency type
     * @param paymentMethodType The payment method type
     */
    public PaymentRequest(Long orderId, BigDecimal amount, CurrencyType currency, PaymentMethodType paymentMethodType) {
        this.orderId = orderId;
        this.amount = amount;
        this.currency = currency;
        this.paymentMethodType = paymentMethodType;
    }

    /**
     * Returns the order ID
     * 
     * @return The order ID for this payment
     */
    public Long getOrderId() {
        return orderId;
    }

    /**
     * Sets the order ID
     * 
     * @param orderId The order ID to set
     */
    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    /**
     * Returns the payment amount
     * 
     * @return The payment amount
     */
    public BigDecimal getAmount() {
        return amount;
    }

    /**
     * Sets the payment amount
     * 
     * @param amount The amount to set
     */
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    /**
     * Returns the currency type
     * 
     * @return The currency type
     */
    public CurrencyType getCurrency() {
        return currency;
    }

    /**
     * Sets the currency type
     * 
     * @param currency The currency type to set
     */
    public void setCurrency(CurrencyType currency) {
        this.currency = currency;
    }

    /**
     * Returns the payment method type
     * 
     * @return The payment method type
     */
    public PaymentMethodType getPaymentMethodType() {
        return paymentMethodType;
    }

    /**
     * Sets the payment method type
     * 
     * @param paymentMethodType The payment method type to set
     */
    public void setPaymentMethodType(PaymentMethodType paymentMethodType) {
        this.paymentMethodType = paymentMethodType;
    }

    /**
     * Returns the payment method token
     * This is typically a secure token representing the payment instrument
     * 
     * @return The payment method token
     */
    public String getPaymentMethodToken() {
        return paymentMethodToken;
    }

    /**
     * Sets the payment method token
     * 
     * @param paymentMethodToken The payment method token to set
     */
    public void setPaymentMethodToken(String paymentMethodToken) {
        this.paymentMethodToken = paymentMethodToken;
    }

    /**
     * Returns the customer reference
     * 
     * @return The customer reference
     */
    public String getCustomerReference() {
        return customerReference;
    }

    /**
     * Sets the customer reference
     * 
     * @param customerReference The customer reference to set
     */
    public void setCustomerReference(String customerReference) {
        this.customerReference = customerReference;
    }

    /**
     * Returns the payment description
     * 
     * @return The payment description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Sets the payment description
     * 
     * @param description The description to set
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Returns whether to save the payment method for future use
     * 
     * @return true if the payment method should be saved, false otherwise
     */
    public boolean isSavePaymentMethod() {
        return savePaymentMethod;
    }

    /**
     * Sets whether to save the payment method
     * 
     * @param savePaymentMethod true to save the payment method, false otherwise
     */
    public void setSavePaymentMethod(boolean savePaymentMethod) {
        this.savePaymentMethod = savePaymentMethod;
    }
    
    /**
     * Validates that all required fields for payment processing are present
     * 
     * @return true if the request is valid, false otherwise
     */
    public boolean isValid() {
        // Basic validation rules
        if (orderId == null || amount == null || currency == null || paymentMethodType == null) {
            return false;
        }
        
        // Amount should be positive
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }
        
        // For certain payment methods, token is required
        if ((paymentMethodType == PaymentMethodType.CREDIT_CARD || 
             paymentMethodType == PaymentMethodType.DEBIT_CARD ||
             paymentMethodType == PaymentMethodType.DIGITAL_WALLET) && 
            (paymentMethodToken == null || paymentMethodToken.isEmpty())) {
            return false;
        }
        
        return true;
    }
    
    /**
     * Returns a formatted string with payment amount and currency
     * 
     * @return Formatted payment amount with currency symbol
     */
    public String getFormattedAmount() {
        return currency != null && amount != null ? currency.format(amount) : "N/A";
    }

    @Override
    public int hashCode() {
        return Objects.hash(orderId, amount, currency, paymentMethodType, paymentMethodToken,
                customerReference, description, savePaymentMethod);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        PaymentRequest other = (PaymentRequest) obj;
        return Objects.equals(orderId, other.orderId) &&
               Objects.equals(amount, other.amount) &&
               currency == other.currency &&
               paymentMethodType == other.paymentMethodType &&
               Objects.equals(paymentMethodToken, other.paymentMethodToken) &&
               Objects.equals(customerReference, other.customerReference) &&
               Objects.equals(description, other.description) &&
               savePaymentMethod == other.savePaymentMethod;
    }

    @Override
    public String toString() {
        return "PaymentRequest [orderId=" + orderId + 
                ", amount=" + (amount != null ? amount : "null") + 
                ", currency=" + currency + 
                ", paymentMethodType=" + paymentMethodType + 
                ", customerReference=" + customerReference + 
                ", description=" + (description != null ? "'" + description + "'" : "null") + 
                ", savePaymentMethod=" + savePaymentMethod + "]";
    }
    
    /**
     * Builder pattern implementation for PaymentRequest
     */
    public static class Builder {
        private final PaymentRequest request;
        
        /**
         * Creates a new builder with required fields
         * 
         * @param orderId The order ID
         * @param amount The payment amount
         * @param currency The currency type
         * @param paymentMethodType The payment method type
         */
        public Builder(Long orderId, BigDecimal amount, CurrencyType currency, PaymentMethodType paymentMethodType) {
            request = new PaymentRequest();
            request.setOrderId(orderId);
            request.setAmount(amount);
            request.setCurrency(currency);
            request.setPaymentMethodType(paymentMethodType);
        }
        
        /**
         * Sets the payment method token
         * 
         * @param token The payment method token
         * @return This builder instance
         */
        public Builder withPaymentMethodToken(String token) {
            request.setPaymentMethodToken(token);
            return this;
        }
        
        /**
         * Sets the customer reference
         * 
         * @param customerRef The customer reference
         * @return This builder instance
         */
        public Builder withCustomerReference(String customerRef) {
            request.setCustomerReference(customerRef);
            return this;
        }
        
        /**
         * Sets the description
         * 
         * @param description The payment description
         * @return This builder instance
         */
        public Builder withDescription(String description) {
            request.setDescription(description);
            return this;
        }
        
        /**
         * Sets whether to save the payment method
         * 
         * @param save true to save the payment method, false otherwise
         * @return This builder instance
         */
        public Builder savePaymentMethod(boolean save) {
            request.setSavePaymentMethod(save);
            return this;
        }
        
        /**
         * Builds and returns the PaymentRequest object
         * 
         * @return The constructed PaymentRequest object
         */
        public PaymentRequest build() {
            return request;
        }
    }
}