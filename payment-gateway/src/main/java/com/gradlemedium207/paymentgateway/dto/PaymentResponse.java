package com.gradlemedium207.paymentgateway.dto;

import com.gradlemedium207.paymentgateway.enums.CurrencyType;
import com.gradlemedium207.paymentgateway.enums.PaymentStatus;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Data transfer object for payment processing responses with transaction details and status.
 * This class is used to transfer payment processing results from the service layer to the
 * presentation layer and clients of the payment gateway.
 * 
 * @since 1.0
 */
public class PaymentResponse implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * Unique identifier for the payment transaction
     */
    private Long paymentId;
    
    /**
     * Status of the payment transaction
     */
    private PaymentStatus status;
    
    /**
     * Reference code from the payment gateway
     */
    private String gatewayReferenceId;
    
    /**
     * Transaction amount
     */
    private BigDecimal amount;
    
    /**
     * Currency code for the transaction
     */
    private String currency;
    
    /**
     * Timestamp of when the transaction was processed
     */
    private LocalDateTime transactionDate;
    
    /**
     * Error message in case of payment failure
     */
    private String errorMessage;
    
    /**
     * Additional details or metadata about the transaction
     */
    private String additionalDetails;
    
    /**
     * Default constructor
     */
    public PaymentResponse() {
    }
    
    /**
     * Constructor with required fields
     *
     * @param paymentId The payment transaction ID
     * @param status The status of the payment
     */
    public PaymentResponse(Long paymentId, PaymentStatus status) {
        this.paymentId = paymentId;
        this.status = status;
        this.transactionDate = LocalDateTime.now();
    }
    
    /**
     * Constructor with all common fields accepting CurrencyType
     *
     * @param paymentId The payment transaction ID
     * @param status The status of the payment
     * @param gatewayReferenceId The reference ID from the payment gateway
     * @param amount The transaction amount
     * @param currency The transaction currency
     */
    public PaymentResponse(Long paymentId, PaymentStatus status, String gatewayReferenceId, 
                           BigDecimal amount, CurrencyType currency) {
        this.paymentId = paymentId;
        this.status = status;
        this.gatewayReferenceId = gatewayReferenceId;
        this.amount = amount;
        this.currency = currency != null ? currency.name() : null;
        this.transactionDate = LocalDateTime.now();
    }
    
    /**
     * Constructor with all common fields
     *
     * @param paymentId The payment transaction ID
     * @param status The status of the payment
     * @param gatewayReferenceId The reference ID from the payment gateway
     * @param amount The transaction amount
     * @param currency The transaction currency code
     */
    public PaymentResponse(Long paymentId, PaymentStatus status, String gatewayReferenceId, 
                           BigDecimal amount, String currency) {
        this.paymentId = paymentId;
        this.status = status;
        this.gatewayReferenceId = gatewayReferenceId;
        this.amount = amount;
        this.currency = currency;
        this.transactionDate = LocalDateTime.now();
    }
    
    /**
     * Returns the payment ID
     *
     * @return The payment ID
     */
    public Long getPaymentId() {
        return paymentId;
    }
    
    /**
     * Sets the payment ID
     *
     * @param paymentId The payment ID to set
     */
    public void setPaymentId(Long paymentId) {
        this.paymentId = paymentId;
    }
    
    /**
     * Returns the payment status
     *
     * @return The payment status
     */
    public PaymentStatus getStatus() {
        return status;
    }
    
    /**
     * Sets the payment status
     *
     * @param status The payment status to set
     */
    public void setStatus(PaymentStatus status) {
        this.status = status;
    }
    
    /**
     * Returns the gateway reference ID
     *
     * @return The gateway reference ID
     */
    public String getGatewayReferenceId() {
        return gatewayReferenceId;
    }
    
    /**
     * Sets the gateway reference ID
     *
     * @param gatewayReferenceId The gateway reference ID to set
     */
    public void setGatewayReferenceId(String gatewayReferenceId) {
        this.gatewayReferenceId = gatewayReferenceId;
    }
    
    /**
     * Returns the transaction amount
     *
     * @return The transaction amount
     */
    public BigDecimal getAmount() {
        return amount;
    }
    
    /**
     * Sets the transaction amount
     *
     * @param amount The transaction amount to set
     */
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
    
    /**
     * Returns the transaction currency
     *
     * @return The transaction currency
     */
    public String getCurrency() {
        return currency;
    }
    
    /**
     * Sets the transaction currency
     *
     * @param currency The transaction currency to set
     */
    public void setCurrency(String currency) {
        this.currency = currency;
    }
    
    /**
     * Returns the transaction date
     *
     * @return The transaction date
     */
    public LocalDateTime getTransactionDate() {
        return transactionDate;
    }
    
    /**
     * Sets the transaction date
     *
     * @param transactionDate The transaction date to set
     */
    public void setTransactionDate(LocalDateTime transactionDate) {
        this.transactionDate = transactionDate;
    }
    
    /**
     * Returns the error message if payment failed
     *
     * @return The error message
     */
    public String getErrorMessage() {
        return errorMessage;
    }
    
    /**
     * Sets the error message
     *
     * @param errorMessage The error message to set
     */
    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
    
    /**
     * Returns additional transaction details
     *
     * @return Additional transaction details
     */
    public String getAdditionalDetails() {
        return additionalDetails;
    }
    
    /**
     * Sets additional transaction details
     *
     * @param additionalDetails Additional transaction details to set
     */
    public void setAdditionalDetails(String additionalDetails) {
        this.additionalDetails = additionalDetails;
    }
    
    /**
     * Checks if the payment was successful
     *
     * @return true if payment status is CAPTURED, false otherwise
     */
    public boolean isSuccessful() {
        return status != null && status.isSuccessful();
    }
    
    /**
     * Creates a successful payment response
     *
     * @param paymentId The payment ID
     * @param gatewayReferenceId The reference ID from the payment gateway
     * @param amount The transaction amount
     * @param currency The transaction currency
     * @return A configured PaymentResponse instance
     */
    public static PaymentResponse createSuccessResponse(Long paymentId, String gatewayReferenceId,
                                                        BigDecimal amount, String currency) {
        return new PaymentResponse(paymentId, PaymentStatus.CAPTURED, gatewayReferenceId, amount, currency);
    }
    
    /**
     * Creates a failed payment response
     *
     * @param paymentId The payment ID (may be null if failure occurred before ID was generated)
     * @param errorMessage The error message describing the failure reason
     * @return A configured PaymentResponse instance
     */
    public static PaymentResponse createFailedResponse(Long paymentId, String errorMessage) {
        PaymentResponse response = new PaymentResponse(paymentId, PaymentStatus.FAILED);
        response.setErrorMessage(errorMessage);
        return response;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        
        PaymentResponse that = (PaymentResponse) o;
        
        return Objects.equals(paymentId, that.paymentId) &&
               status == that.status &&
               Objects.equals(gatewayReferenceId, that.gatewayReferenceId) &&
               Objects.equals(amount, that.amount) &&
               Objects.equals(currency, that.currency);
    }

    @Override
    public int hashCode() {
        return Objects.hash(paymentId, status, gatewayReferenceId, amount, currency);
    }

    @Override
    public String toString() {
        return "PaymentResponse{" +
               "paymentId=" + paymentId +
               ", status=" + status +
               ", gatewayReferenceId='" + gatewayReferenceId + '\'' +
               ", amount=" + amount +
               ", currency='" + currency + '\'' +
               ", transactionDate=" + transactionDate +
               // Not including error message and additional details in toString for security reasons
               '}';
    }
}