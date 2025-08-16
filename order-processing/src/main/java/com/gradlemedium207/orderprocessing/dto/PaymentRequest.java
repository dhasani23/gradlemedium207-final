package com.gradlemedium207.orderprocessing.dto;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Request DTO for payment processing coordination.
 * This class represents the data required for processing a payment request
 * and contains validation logic to ensure all required fields are provided
 * and have valid values.
 */
public class PaymentRequest {

    private Long userId;
    private Long orderId;
    private BigDecimal amount;
    private String currency;
    private String paymentMethod;
    private String customerEmail;
    private String billingAddress;

    /**
     * Default constructor
     */
    public PaymentRequest() {
    }

    /**
     * Constructor with all required fields including userId
     *
     * @param userId ID of the user making the payment
     * @param orderId ID of the order for payment
     * @param amount Payment amount
     * @param currency Currency code
     * @param paymentMethod Payment method
     * @param customerEmail Customer email for payment
     * @param billingAddress Billing address
     */
    public PaymentRequest(Long userId, Long orderId, BigDecimal amount, String currency,
                          String paymentMethod, String customerEmail, String billingAddress) {
        this.userId = userId;
        this.orderId = orderId;
        this.amount = amount;
        this.currency = currency;
        this.paymentMethod = paymentMethod;
        this.customerEmail = customerEmail;
        this.billingAddress = billingAddress;
    }

    /**
     * Validates the payment request.
     * Ensures that all required fields are present and valid:
     * - userId must not be null
     * - orderId must not be null
     * - amount must not be null and must be positive
     * - currency must not be null or empty
     * - paymentMethod must not be null or empty
     * - customerEmail must not be null and must be in a valid format
     * - billingAddress must not be null or empty
     *
     * @return true if the payment request is valid, false otherwise
     */
    public boolean validate() {
        // Check if userId is valid
        if (userId == null) {
            return false;
        }
        
        // Check if orderId is valid
        if (orderId == null) {
            return false;
        }

        // Check if amount is valid
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }

        // Check if currency is valid
        if (currency == null || currency.trim().isEmpty()) {
            return false;
        }

        // Check if paymentMethod is valid
        if (paymentMethod == null || paymentMethod.trim().isEmpty()) {
            return false;
        }

        // Check if customerEmail is valid
        if (customerEmail == null || !isValidEmail(customerEmail)) {
            return false;
        }

        // Check if billingAddress is valid
        if (billingAddress == null || billingAddress.trim().isEmpty()) {
            return false;
        }

        return true;
    }

    /**
     * Validates email format using a simple regex pattern.
     * 
     * @param email Email to validate
     * @return true if email is in a valid format, false otherwise
     */
    private boolean isValidEmail(String email) {
        // Simple email validation regex
        // FIXME: Consider using a more robust email validation method
        return email.matches("^[A-Za-z0-9+_.-]+@(.+)$");
    }

    /**
     * Gets the user ID
     * @return the user ID
     */
    public Long getUserId() {
        return userId;
    }

    /**
     * Sets the user ID
     * @param userId the user ID to set
     */
    public void setUserId(Long userId) {
        this.userId = userId;
    }

    /**
     * Gets the order ID
     * @return the order ID
     */
    public Long getOrderId() {
        return orderId;
    }

    /**
     * Sets the order ID
     * @param orderId the order ID to set
     */
    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    /**
     * Gets the payment amount
     * @return the payment amount
     */
    public BigDecimal getAmount() {
        return amount;
    }

    /**
     * Sets the payment amount
     * @param amount the payment amount to set
     */
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    /**
     * Gets the currency code
     * @return the currency code
     */
    public String getCurrency() {
        return currency;
    }

    /**
     * Sets the currency code
     * @param currency the currency code to set
     */
    public void setCurrency(String currency) {
        this.currency = currency;
    }

    /**
     * Gets the payment method
     * @return the payment method
     */
    public String getPaymentMethod() {
        return paymentMethod;
    }

    /**
     * Sets the payment method
     * @param paymentMethod the payment method to set
     */
    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    /**
     * Gets the customer email
     * @return the customer email
     */
    public String getCustomerEmail() {
        return customerEmail;
    }

    /**
     * Sets the customer email
     * @param customerEmail the customer email to set
     */
    public void setCustomerEmail(String customerEmail) {
        this.customerEmail = customerEmail;
    }

    /**
     * Gets the billing address
     * @return the billing address
     */
    public String getBillingAddress() {
        return billingAddress;
    }

    /**
     * Sets the billing address
     * @param billingAddress the billing address to set
     */
    public void setBillingAddress(String billingAddress) {
        this.billingAddress = billingAddress;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PaymentRequest that = (PaymentRequest) o;
        return Objects.equals(userId, that.userId) &&
                Objects.equals(orderId, that.orderId) &&
                Objects.equals(amount, that.amount) &&
                Objects.equals(currency, that.currency) &&
                Objects.equals(paymentMethod, that.paymentMethod) &&
                Objects.equals(customerEmail, that.customerEmail) &&
                Objects.equals(billingAddress, that.billingAddress);
    }

    @Override
    public int hashCode() {
        return Objects.hash(userId, orderId, amount, currency, paymentMethod, customerEmail, billingAddress);
    }

    @Override
    public String toString() {
        return "PaymentRequest{" +
                "userId=" + userId +
                ", orderId=" + orderId +
                ", amount=" + amount +
                ", currency='" + currency + '\'' +
                ", paymentMethod='" + paymentMethod + '\'' +
                ", customerEmail='" + customerEmail + '\'' +
                ", billingAddress='" + billingAddress + '\'' +
                '}';
    }
}