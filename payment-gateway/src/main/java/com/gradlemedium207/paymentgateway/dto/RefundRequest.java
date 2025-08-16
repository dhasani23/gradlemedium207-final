package com.gradlemedium207.paymentgateway.dto;

import com.gradlemedium207.paymentgateway.enums.CurrencyType;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Objects;

/**
 * Data transfer object for refund requests with payment ID, amount, reason, and transaction reference.
 * This class handles the information needed to process a refund through the payment gateway.
 * 
 * @author Payment Gateway Team
 * @version 1.0
 */
public class RefundRequest implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private Long paymentId;
    private BigDecimal amount;
    private String reason;
    private String transactionReference;
    private CurrencyType currencyType;
    private boolean fullRefund;
    
    /**
     * Default constructor for serialization frameworks
     */
    public RefundRequest() {
        // Default constructor for frameworks
    }
    
    /**
     * Constructor for creating a full refund request
     * 
     * @param paymentId The ID of the payment to refund
     * @param reason The reason for the refund
     */
    public RefundRequest(Long paymentId, String reason) {
        this.paymentId = paymentId;
        this.reason = reason;
        this.fullRefund = true;
    }
    
    /**
     * Constructor for creating a partial refund request
     * 
     * @param paymentId The ID of the payment to refund
     * @param amount The amount to refund
     * @param currencyType The currency of the refund amount
     * @param reason The reason for the refund
     */
    public RefundRequest(Long paymentId, BigDecimal amount, CurrencyType currencyType, String reason) {
        this.paymentId = paymentId;
        this.amount = amount;
        this.currencyType = currencyType;
        this.reason = reason;
        this.fullRefund = false;
    }
    
    /**
     * Returns the payment ID to refund
     * 
     * @return The payment ID
     */
    public Long getPaymentId() {
        return paymentId;
    }
    
    /**
     * Sets the payment ID to refund
     * 
     * @param paymentId The payment ID
     */
    public void setPaymentId(Long paymentId) {
        this.paymentId = paymentId;
    }
    
    /**
     * Returns the refund amount
     * 
     * @return The amount to refund
     */
    public BigDecimal getAmount() {
        return amount;
    }
    
    /**
     * Sets the refund amount
     * 
     * @param amount The amount to refund
     */
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
        // If amount is set, this cannot be a full refund
        if (amount != null) {
            this.fullRefund = false;
        }
    }
    
    /**
     * Returns the reason for the refund
     * 
     * @return The refund reason
     */
    public String getReason() {
        return reason;
    }
    
    /**
     * Sets the reason for the refund
     * 
     * @param reason The refund reason
     */
    public void setReason(String reason) {
        this.reason = reason;
    }
    
    /**
     * Returns the transaction reference
     * 
     * @return The transaction reference
     */
    public String getTransactionReference() {
        return transactionReference;
    }
    
    /**
     * Returns the transaction ID
     * 
     * @return The transaction ID (same as transaction reference)
     */
    public String getTransactionId() {
        return transactionReference;
    }
    
    /**
     * Sets the transaction reference
     * 
     * @param transactionReference The transaction reference
     */
    public void setTransactionReference(String transactionReference) {
        this.transactionReference = transactionReference;
    }
    
    /**
     * Returns the currency type
     * 
     * @return The currency type
     */
    public CurrencyType getCurrencyType() {
        return currencyType;
    }
    
    /**
     * Returns the currency for compatibility
     * 
     * @return The currency
     */
    public CurrencyType getCurrency() {
        return currencyType;
    }
    
    /**
     * Sets the currency type
     * 
     * @param currencyType The currency type
     */
    public void setCurrencyType(CurrencyType currencyType) {
        this.currencyType = currencyType;
    }
    
    /**
     * Checks if this is a full refund request
     * 
     * @return true if full refund, false if partial refund
     */
    public boolean isFullRefund() {
        return fullRefund;
    }
    
    /**
     * Sets whether this is a full refund request
     * 
     * @param fullRefund true for full refund, false for partial refund
     */
    public void setFullRefund(boolean fullRefund) {
        this.fullRefund = fullRefund;
        
        // If set to full refund, amount should be null
        if (fullRefund) {
            this.amount = null;
        }
    }
    
    /**
     * Validates the refund request
     * 
     * @return true if the request is valid, false otherwise
     */
    public boolean isValid() {
        if (paymentId == null) {
            return false;
        }
        
        if (!fullRefund) {
            // For partial refunds, amount and currency must be specified
            return amount != null && amount.compareTo(BigDecimal.ZERO) > 0 && currencyType != null;
        }
        
        return true;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        RefundRequest that = (RefundRequest) o;
        return fullRefund == that.fullRefund &&
                Objects.equals(paymentId, that.paymentId) &&
                Objects.equals(amount, that.amount) &&
                Objects.equals(reason, that.reason) &&
                Objects.equals(transactionReference, that.transactionReference) &&
                currencyType == that.currencyType;
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(paymentId, amount, reason, transactionReference, currencyType, fullRefund);
    }
    
    @Override
    public String toString() {
        return "RefundRequest{" +
                "paymentId=" + paymentId +
                ", amount=" + amount +
                ", currencyType=" + currencyType +
                ", fullRefund=" + fullRefund +
                ", reason='" + reason + '\'' +
                ", transactionReference='" + transactionReference + '\'' +
                '}';
    }
}