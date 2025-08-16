package com.gradlemedium207.paymentgateway.model;

import com.gradlemedium207.common.model.BaseEntity;
import com.gradlemedium207.paymentgateway.enums.CurrencyType;
import com.gradlemedium207.paymentgateway.enums.PaymentGatewayType;
import com.gradlemedium207.paymentgateway.enums.PaymentStatus;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.Date;

/**
 * Core payment entity that tracks payment transactions with status, amount, currency,
 * and gateway information.
 * <p>
 * This class represents the central payment record in the system and manages
 * all aspects of a payment throughout its lifecycle. It maintains references to
 * the payment method used, the current status, transaction amount and currency,
 * as well as metadata about the payment gateway used to process the transaction.
 * </p>
 */
@Entity
@Table(name = "payments")
public class Payment extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "payment_method_id")
    private PaymentMethod paymentMethod;

    @Column(name = "amount", nullable = false, precision = 19, scale = 4)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(name = "currency", nullable = false)
    private CurrencyType currency;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private PaymentStatus status;

    @Enumerated(EnumType.STRING)
    @Column(name = "gateway_type")
    private PaymentGatewayType gatewayType;

    @Column(name = "gateway_transaction_id")
    private String gatewayTransactionId;

    @Column(name = "gateway_reference")
    private String gatewayReference;

    @Column(name = "order_id")
    private Long orderId;

    @Column(name = "order_reference")
    private String orderReference;

    @Column(name = "payment_date")
    @Temporal(TemporalType.TIMESTAMP)
    private Date paymentDate;

    @Column(name = "error_code")
    private String errorCode;

    @Column(name = "error_message", length = 500)
    private String errorMessage;

    @Column(name = "description", length = 1000)
    private String description;

    /**
     * Default constructor required by JPA
     */
    public Payment() {
        // Required by JPA
    }

    /**
     * Constructor with essential payment details
     * 
     * @param paymentMethod the payment method used
     * @param amount the payment amount
     * @param currency the currency of the payment
     * @param status initial payment status
     */
    public Payment(PaymentMethod paymentMethod, BigDecimal amount, CurrencyType currency, PaymentStatus status) {
        this.paymentMethod = paymentMethod;
        this.amount = amount;
        this.currency = currency;
        this.status = status;
        this.paymentDate = new Date();
    }

    /**
     * Returns the payment ID
     * 
     * @return the unique identifier of this payment
     */
    @Override
    public Long getId() {
        return super.getId();
    }

    /**
     * Gets the payment method used for this payment
     * 
     * @return the payment method
     */
    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    /**
     * Sets the payment method for this payment
     * 
     * @param paymentMethod the payment method to set
     */
    public void setPaymentMethod(PaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    /**
     * Gets the payment amount
     * 
     * @return the payment amount
     */
    public BigDecimal getAmount() {
        return amount;
    }

    /**
     * Sets the payment amount
     * 
     * @param amount the payment amount to set
     */
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    /**
     * Gets the currency of the payment
     * 
     * @return the currency type
     */
    public CurrencyType getCurrency() {
        return currency;
    }

    /**
     * Sets the currency of the payment
     * 
     * @param currency the currency to set
     */
    public void setCurrency(CurrencyType currency) {
        this.currency = currency;
    }

    /**
     * Gets the current status of the payment
     * 
     * @return the payment status
     */
    public PaymentStatus getStatus() {
        return status;
    }

    /**
     * Updates the status of the payment
     * 
     * @param status the new payment status
     */
    public void setStatus(PaymentStatus status) {
        this.status = status;
    }

    /**
     * Gets the payment gateway type used to process this payment
     * 
     * @return the gateway type
     */
    public PaymentGatewayType getGatewayType() {
        return gatewayType;
    }

    /**
     * Sets the payment gateway type
     * 
     * @param gatewayType the gateway type to set
     */
    public void setGatewayType(PaymentGatewayType gatewayType) {
        this.gatewayType = gatewayType;
    }

    /**
     * Gets the transaction ID assigned by the payment gateway
     * 
     * @return the gateway transaction ID
     */
    public String getGatewayTransactionId() {
        return gatewayTransactionId;
    }

    /**
     * Sets the transaction ID assigned by the payment gateway
     * 
     * @param gatewayTransactionId the gateway transaction ID to set
     */
    public void setGatewayTransactionId(String gatewayTransactionId) {
        this.gatewayTransactionId = gatewayTransactionId;
    }

    /**
     * Gets the gateway reference for this payment
     * 
     * @return the gateway reference
     */
    public String getGatewayReference() {
        return gatewayReference;
    }

    /**
     * Sets the gateway reference for this payment
     * 
     * @param gatewayReference the gateway reference to set
     */
    public void setGatewayReference(String gatewayReference) {
        this.gatewayReference = gatewayReference;
    }
    
    /**
     * Gets the order ID associated with this payment
     * 
     * @return the order ID
     */
    public Long getOrderId() {
        return orderId;
    }

    /**
     * Sets the order ID associated with this payment
     * 
     * @param orderId the order ID to set
     */
    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    /**
     * Gets the order reference associated with this payment
     * 
     * @return the order reference
     */
    public String getOrderReference() {
        return orderReference;
    }

    /**
     * Sets the order reference associated with this payment
     * 
     * @param orderReference the order reference to set
     */
    public void setOrderReference(String orderReference) {
        this.orderReference = orderReference;
    }

    /**
     * Gets the date when the payment was processed
     * 
     * @return the payment date
     */
    public Date getPaymentDate() {
        return paymentDate;
    }

    /**
     * Sets the date when the payment was processed
     * 
     * @param paymentDate the payment date to set
     */
    public void setPaymentDate(Date paymentDate) {
        this.paymentDate = paymentDate;
    }

    /**
     * Gets the error code if payment processing failed
     * 
     * @return the error code
     */
    public String getErrorCode() {
        return errorCode;
    }

    /**
     * Sets the error code if payment processing failed
     * 
     * @param errorCode the error code to set
     */
    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }

    /**
     * Gets the error message if payment processing failed
     * 
     * @return the error message
     */
    public String getErrorMessage() {
        return errorMessage;
    }

    /**
     * Sets the error message if payment processing failed
     * 
     * @param errorMessage the error message to set
     */
    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    /**
     * Gets the payment description
     * 
     * @return the payment description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Sets the payment description
     * 
     * @param description the description to set
     */
    public void setDescription(String description) {
        this.description = description;
    }
    
    /**
     * Checks if the payment has been successfully processed
     * 
     * @return true if the payment was successful, false otherwise
     */
    @Transient
    public boolean isSuccessful() {
        return this.status == PaymentStatus.CAPTURED || this.status == PaymentStatus.SETTLED;
    }
    
    /**
     * Checks if the payment can be refunded
     * 
     * @return true if the payment can be refunded, false otherwise
     */
    @Transient
    public boolean isRefundable() {
        return this.status == PaymentStatus.CAPTURED || this.status == PaymentStatus.SETTLED;
    }
    
    /**
     * Checks if the payment is in a pending state
     * 
     * @return true if the payment is pending, false otherwise
     */
    @Transient
    public boolean isPending() {
        return this.status == PaymentStatus.PENDING || this.status == PaymentStatus.AUTHORIZED;
    }

    // TODO: Add methods for payment lifecycle management (authorize, capture, void, refund)
    
    // TODO: Implement audit trail for payment status changes
    
    // FIXME: Consider adding encryption for sensitive payment details
    
    @Override
    public String toString() {
        return "Payment{" +
                "id=" + getId() +
                ", status=" + status +
                ", amount=" + amount +
                ", currency=" + currency +
                ", gatewayType=" + gatewayType +
                ", paymentDate=" + paymentDate +
                '}';
    }
}