package com.gradlemedium207.paymentgateway.model;

import com.gradlemedium207.common.model.BaseEntity;
import com.gradlemedium207.paymentgateway.enums.PaymentStatus;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.Date;

/**
 * Entity representing individual payment transactions including authorization, capture, refund operations.
 * 
 * This class tracks individual payment operations that occur on a Payment throughout its lifecycle.
 * Each transaction represents a specific operation (authorization, capture, refund, etc.) with 
 * its own status, amount, and gateway-specific information.
 */
@Entity
@Table(name = "payment_transactions")
public class PaymentTransaction extends BaseEntity {
    
    /**
     * Reference to the parent payment
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "payment_id", nullable = false)
    private Payment payment;
    
    /**
     * The type of transaction (AUTH, CAPTURE, REFUND, VOID, etc.)
     */
    @Column(name = "transaction_type", nullable = false, length = 50)
    private String transactionType;
    
    /**
     * Transaction amount (might be different from payment amount for partial operations)
     */
    @Column(name = "amount", precision = 19, scale = 4)
    private BigDecimal amount;
    
    /**
     * Transaction status
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private PaymentStatus status;
    
    /**
     * Transaction identifier from the payment gateway
     */
    @Column(name = "gateway_transaction_id")
    private String gatewayTransactionId;
    
    /**
     * Response code from the payment gateway
     */
    @Column(name = "response_code", length = 50)
    private String responseCode;
    
    /**
     * Response message from the payment gateway
     */
    @Column(name = "response_message", length = 255)
    private String responseMessage;
    
    /**
     * Raw response data from the gateway (JSON/XML)
     */
    @Column(name = "raw_response", length = 4000)
    private String rawResponse;
    
    /**
     * When the transaction was processed
     */
    @Column(name = "transaction_date", nullable = false)
    @Temporal(TemporalType.TIMESTAMP)
    private Date transactionDate;

    /**
     * Default constructor required by JPA
     */
    public PaymentTransaction() {
        // Required by JPA
        this.transactionDate = new Date();
    }

    /**
     * Constructor with essential transaction details
     * 
     * @param payment the parent payment
     * @param transactionType the type of transaction
     * @param amount the transaction amount
     * @param status the transaction status
     */
    public PaymentTransaction(Payment payment, String transactionType, BigDecimal amount, PaymentStatus status) {
        this.payment = payment;
        this.transactionType = transactionType;
        this.amount = amount;
        this.status = status;
        this.transactionDate = new Date();
    }

    /**
     * Returns the transaction ID
     * 
     * @return the unique identifier of this transaction
     */
    @Override
    public Long getId() {
        return super.getId();
    }
    
    /**
     * Gets the parent payment
     * 
     * @return the payment
     */
    public Payment getPayment() {
        return payment;
    }

    /**
     * Sets the parent payment
     * 
     * @param payment the payment to set
     */
    public void setPayment(Payment payment) {
        this.payment = payment;
    }

    /**
     * Gets the transaction type
     * 
     * @return the transaction type
     */
    public String getTransactionType() {
        return transactionType;
    }

    /**
     * Sets the transaction type
     * 
     * @param transactionType the transaction type to set
     */
    public void setTransactionType(String transactionType) {
        this.transactionType = transactionType;
    }

    /**
     * Gets the transaction amount
     * 
     * @return the amount
     */
    public BigDecimal getAmount() {
        return amount;
    }

    /**
     * Sets the transaction amount
     * 
     * @param amount the amount to set
     */
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    /**
     * Gets the transaction status
     * 
     * @return the status
     */
    public PaymentStatus getStatus() {
        return status;
    }

    /**
     * Sets the transaction status
     * 
     * @param status the status to set
     */
    public void setStatus(PaymentStatus status) {
        this.status = status;
    }

    /**
     * Gets the gateway transaction ID
     * 
     * @return the gateway transaction ID
     */
    public String getGatewayTransactionId() {
        return gatewayTransactionId;
    }

    /**
     * Sets the gateway transaction ID
     * 
     * @param gatewayTransactionId the gateway transaction ID to set
     */
    public void setGatewayTransactionId(String gatewayTransactionId) {
        this.gatewayTransactionId = gatewayTransactionId;
    }

    /**
     * Gets the response code from the payment gateway
     * 
     * @return the response code
     */
    public String getResponseCode() {
        return responseCode;
    }

    /**
     * Sets the response code from the payment gateway
     * 
     * @param responseCode the response code to set
     */
    public void setResponseCode(String responseCode) {
        this.responseCode = responseCode;
    }

    /**
     * Gets the response message from the payment gateway
     * 
     * @return the response message
     */
    public String getResponseMessage() {
        return responseMessage;
    }

    /**
     * Sets the response message from the payment gateway
     * 
     * @param responseMessage the response message to set
     */
    public void setResponseMessage(String responseMessage) {
        this.responseMessage = responseMessage;
    }

    /**
     * Gets the raw response from the payment gateway
     * 
     * @return the raw response
     */
    public String getRawResponse() {
        return rawResponse;
    }

    /**
     * Sets the raw response from the payment gateway
     * 
     * @param rawResponse the raw response to set
     */
    public void setRawResponse(String rawResponse) {
        this.rawResponse = rawResponse;
    }

    /**
     * Gets the transaction date
     * 
     * @return the transaction date
     */
    public Date getTransactionDate() {
        return transactionDate;
    }

    /**
     * Sets the transaction date
     * 
     * @param transactionDate the transaction date to set
     */
    public void setTransactionDate(Date transactionDate) {
        this.transactionDate = transactionDate;
    }

    /**
     * Determines if this transaction was successful
     * 
     * @return true if the transaction was successful, false otherwise
     */
    @Transient
    public boolean isSuccessful() {
        return this.status == PaymentStatus.CAPTURED || 
               this.status == PaymentStatus.AUTHORIZED;
    }
    
    /**
     * Creates a new transaction for an authorization operation
     * 
     * @param payment the parent payment
     * @param amount the amount to authorize
     * @param status the initial status
     * @return a new authorization transaction
     */
    public static PaymentTransaction createAuthorizationTransaction(Payment payment, BigDecimal amount, PaymentStatus status) {
        return new PaymentTransaction(payment, "AUTHORIZE", amount, status);
    }
    
    /**
     * Creates a new transaction for a capture operation
     * 
     * @param payment the parent payment
     * @param amount the amount to capture
     * @param status the initial status
     * @return a new capture transaction
     */
    public static PaymentTransaction createCaptureTransaction(Payment payment, BigDecimal amount, PaymentStatus status) {
        return new PaymentTransaction(payment, "CAPTURE", amount, status);
    }
    
    /**
     * Creates a new transaction for a refund operation
     * 
     * @param payment the parent payment
     * @param amount the amount to refund
     * @param status the initial status
     * @return a new refund transaction
     */
    public static PaymentTransaction createRefundTransaction(Payment payment, BigDecimal amount, PaymentStatus status) {
        return new PaymentTransaction(payment, "REFUND", amount, status);
    }
    
    /**
     * Creates a new transaction for a void operation
     * 
     * @param payment the parent payment
     * @param status the initial status
     * @return a new void transaction
     */
    public static PaymentTransaction createVoidTransaction(Payment payment, PaymentStatus status) {
        return new PaymentTransaction(payment, "VOID", payment.getAmount(), status);
    }

    // TODO: Add support for transaction metadata to store additional information

    // TODO: Implement method to update transaction with gateway response

    // FIXME: Consider adding validation to ensure transaction type is one of the allowed values

    @Override
    public String toString() {
        return "PaymentTransaction{" +
               "id=" + getId() +
               ", payment=" + (payment != null ? payment.getId() : "null") +
               ", transactionType='" + transactionType + '\'' +
               ", amount=" + amount +
               ", status=" + status +
               ", transactionDate=" + transactionDate +
               ", gatewayTransactionId='" + gatewayTransactionId + '\'' +
               '}';
    }
}