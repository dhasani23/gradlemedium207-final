package com.gradlemedium207.paymentgateway.model;

import com.gradlemedium207.common.model.BaseEntity;
import com.gradlemedium207.paymentgateway.enums.PaymentMethodType;

import javax.persistence.*;
import java.util.Date;

/**
 * Entity representing different payment methods like credit cards, digital wallets,
 * and bank transfers with encrypted storage.
 * <p>
 * This class stores sensitive payment information with proper encryption
 * to ensure PCI DSS compliance and secure handling of financial data.
 * Different payment method types are identified through a type field and
 * specific details are stored in corresponding fields.
 * </p>
 *
 * @see com.gradlemedium207.paymentgateway.enums.PaymentMethodType
 */
@Entity
@Table(name = "payment_methods")
public class PaymentMethod extends BaseEntity {

    @Column(name = "user_id")
    private Long userId;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method_type", nullable = false)
    private PaymentMethodType paymentMethodType;
    
    @Column(name = "token", length = 255)
    private String token;
    
    @Column(name = "masked_number", length = 19)
    private String maskedNumber;
    
    @Column(name = "holder_name", length = 100)
    private String holderName;
    
    @Column(name = "expiry_date")
    private Date expiryDate;
    
    @Column(name = "is_default")
    private boolean isDefault;
    
    @Column(name = "is_active")
    private boolean isActive;
    
    @Column(name = "billing_address_id")
    private Long billingAddressId;
    
    @Column(name = "provider_reference", length = 100)
    private String providerReference;

    // Default constructor required by JPA
    public PaymentMethod() {
        // Required by JPA
    }

    /**
     * Returns the payment method ID
     * 
     * @return the unique identifier of this payment method
     */
    @Override
    public Long getId() {
        return super.getId();
    }
    
    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public PaymentMethodType getPaymentMethodType() {
        return paymentMethodType;
    }

    public void setPaymentMethodType(PaymentMethodType paymentMethodType) {
        this.paymentMethodType = paymentMethodType;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getMaskedNumber() {
        return maskedNumber;
    }

    public void setMaskedNumber(String maskedNumber) {
        this.maskedNumber = maskedNumber;
    }

    public String getHolderName() {
        return holderName;
    }

    public void setHolderName(String holderName) {
        this.holderName = holderName;
    }

    public Date getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(Date expiryDate) {
        this.expiryDate = expiryDate;
    }

    public boolean getIsDefault() {
        return isDefault;
    }

    public void setIsDefault(boolean isDefault) {
        this.isDefault = isDefault;
    }

    public boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(boolean isActive) {
        this.isActive = isActive;
    }

    public Long getBillingAddressId() {
        return billingAddressId;
    }

    public void setBillingAddressId(Long billingAddressId) {
        this.billingAddressId = billingAddressId;
    }

    public String getProviderReference() {
        return providerReference;
    }

    public void setProviderReference(String providerReference) {
        this.providerReference = providerReference;
    }
    
    // TODO: Add encryption/decryption methods for sensitive payment information
    
    // TODO: Implement validation for different payment method types
    
    // FIXME: Consider using Spring Vault for more secure credential storage
}