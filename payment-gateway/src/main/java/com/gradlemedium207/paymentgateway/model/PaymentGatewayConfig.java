package com.gradlemedium207.paymentgateway.model;

import com.gradlemedium207.common.entity.BaseEntity;
import org.springframework.util.StringUtils;

import javax.persistence.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Configuration entity for payment gateway settings and credentials with encryption support.
 * This class stores configuration details for different payment gateways including API keys,
 * endpoints, merchant IDs, and other gateway-specific settings.
 * 
 * Sensitive fields like API keys and secrets are stored in encrypted format.
 */
@Entity
@Table(name = "payment_gateway_config")
public class PaymentGatewayConfig extends BaseEntity {

    @Column(name = "gateway_name", nullable = false)
    private String gatewayName;

    @Column(name = "gateway_type", nullable = false)
    private String gatewayType;

    @Column(name = "api_key", nullable = true)
    private String apiKey;

    @Column(name = "api_secret", nullable = true)
    private String apiSecret;

    @Column(name = "merchant_id", nullable = true)
    private String merchantId;

    @Column(name = "endpoint_url", nullable = true)
    private String endpointUrl;

    @Column(name = "webhook_url", nullable = true)
    private String webhookUrl;

    @Column(name = "is_sandbox", nullable = false)
    private Boolean isSandbox = false;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "payment_gateway_config_properties", 
            joinColumns = @JoinColumn(name = "config_id"))
    @MapKeyColumn(name = "property_key")
    @Column(name = "property_value")
    private Map<String, String> additionalProperties = new HashMap<>();

    @Column(name = "timeout_seconds", nullable = true)
    private Integer timeoutSeconds = 30;

    @Column(name = "retry_attempts", nullable = true)
    private Integer retryAttempts = 3;

    /**
     * Default constructor
     */
    public PaymentGatewayConfig() {
    }
    
    /**
     * Constructor with essential parameters
     * 
     * @param gatewayName the name of the gateway
     * @param gatewayType the type of the gateway
     * @param isSandbox whether this is a sandbox configuration
     */
    public PaymentGatewayConfig(String gatewayName, String gatewayType, Boolean isSandbox) {
        this.gatewayName = gatewayName;
        this.gatewayType = gatewayType;
        this.isSandbox = isSandbox;
    }

    /**
     * Returns the configuration ID
     * 
     * @return the unique identifier for this configuration
     */
    @Override
    public Long getId() {
        return super.getId();
    }

    public String getGatewayName() {
        return gatewayName;
    }

    public void setGatewayName(String gatewayName) {
        this.gatewayName = gatewayName;
    }

    public String getGatewayType() {
        return gatewayType;
    }

    public void setGatewayType(String gatewayType) {
        this.gatewayType = gatewayType;
    }

    /**
     * Returns the API key (should be decrypted when needed)
     * 
     * @return the encrypted API key
     */
    public String getApiKey() {
        return apiKey;
    }

    /**
     * Sets the API key (should be encrypted before storing)
     * 
     * @param apiKey the API key to encrypt and store
     */
    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    /**
     * Returns the API secret (should be decrypted when needed)
     * 
     * @return the encrypted API secret
     */
    public String getApiSecret() {
        return apiSecret;
    }

    /**
     * Sets the API secret (should be encrypted before storing)
     * 
     * @param apiSecret the API secret to encrypt and store
     */
    public void setApiSecret(String apiSecret) {
        this.apiSecret = apiSecret;
    }

    public String getMerchantId() {
        return merchantId;
    }

    public void setMerchantId(String merchantId) {
        this.merchantId = merchantId;
    }

    public String getEndpointUrl() {
        return endpointUrl;
    }

    public void setEndpointUrl(String endpointUrl) {
        this.endpointUrl = endpointUrl;
    }

    public String getWebhookUrl() {
        return webhookUrl;
    }

    public void setWebhookUrl(String webhookUrl) {
        this.webhookUrl = webhookUrl;
    }

    public Boolean getIsSandbox() {
        return isSandbox;
    }

    public void setIsSandbox(Boolean isSandbox) {
        this.isSandbox = isSandbox;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public Map<String, String> getAdditionalProperties() {
        return additionalProperties;
    }

    public void setAdditionalProperties(Map<String, String> additionalProperties) {
        this.additionalProperties = additionalProperties;
    }

    /**
     * Adds a new property to the additional properties map
     * 
     * @param key property key
     * @param value property value
     * @return this config object for chaining
     */
    public PaymentGatewayConfig addProperty(String key, String value) {
        if (key != null && !key.isEmpty()) {
            this.additionalProperties.put(key, value);
        }
        return this;
    }

    /**
     * Gets a property value from the additional properties map
     * 
     * @param key the property key
     * @return the property value or null if not found
     */
    public String getProperty(String key) {
        return this.additionalProperties.get(key);
    }

    /**
     * Removes a property from the additional properties map
     * 
     * @param key the property key to remove
     * @return true if property was removed, false otherwise
     */
    public boolean removeProperty(String key) {
        if (this.additionalProperties.containsKey(key)) {
            this.additionalProperties.remove(key);
            return true;
        }
        return false;
    }

    public Integer getTimeoutSeconds() {
        return timeoutSeconds;
    }

    public void setTimeoutSeconds(Integer timeoutSeconds) {
        this.timeoutSeconds = timeoutSeconds;
    }

    public Integer getRetryAttempts() {
        return retryAttempts;
    }

    public void setRetryAttempts(Integer retryAttempts) {
        this.retryAttempts = retryAttempts;
    }

    /**
     * Checks if this configuration is valid and can be used for processing payments.
     * A valid configuration needs to have:
     * 1. A non-empty gateway name and type
     * 2. Either API key + API secret or merchant ID
     * 3. A valid endpoint URL
     * 4. Is marked as active
     * 
     * @return true if the configuration is valid, false otherwise
     */
    public boolean isValid() {
        // Check basic required fields
        if (!StringUtils.hasText(gatewayName) || !StringUtils.hasText(gatewayType)) {
            return false;
        }
        
        // Check credentials - either API key + secret OR merchant ID must be present
        boolean hasApiCredentials = StringUtils.hasText(apiKey) && StringUtils.hasText(apiSecret);
        boolean hasMerchantId = StringUtils.hasText(merchantId);
        
        if (!hasApiCredentials && !hasMerchantId) {
            return false;
        }
        
        // Check endpoint URL
        if (!StringUtils.hasText(endpointUrl)) {
            return false;
        }
        
        // Check if active
        return isActive != null && isActive;
    }

    /**
     * Returns the appropriate base URL for API calls based on whether
     * this is a sandbox or production configuration
     *
     * @return the base URL to use for API calls
     */
    public String getBaseUrl() {
        // If endpoint URL already contains sandbox/production indicator, return as is
        if (StringUtils.hasText(endpointUrl)) {
            return endpointUrl;
        }
        
        // Otherwise, generate a URL based on gateway type and sandbox flag
        String baseUrl = "https://api.";
        
        if (Boolean.TRUE.equals(isSandbox)) {
            baseUrl += "sandbox.";
        }
        
        baseUrl += gatewayType.toLowerCase() + ".com";
        
        return baseUrl;
    }
    
    /**
     * Generates a configuration identifier for logging and tracking purposes
     * 
     * @return a string identifier for this configuration
     */
    public String getConfigIdentifier() {
        StringBuilder identifier = new StringBuilder();
        identifier.append(gatewayName);
        identifier.append("/");
        identifier.append(gatewayType);
        
        if (StringUtils.hasText(merchantId)) {
            identifier.append("/");
            identifier.append(merchantId);
        }
        
        if (Boolean.TRUE.equals(isSandbox)) {
            identifier.append(" [SANDBOX]");
        }
        
        return identifier.toString();
    }

    @Override
    public String toString() {
        return "PaymentGatewayConfig{" +
                "id=" + getId() +
                ", gatewayName='" + gatewayName + '\'' +
                ", gatewayType='" + gatewayType + '\'' +
                ", merchantId='" + merchantId + '\'' +
                ", endpointUrl='" + endpointUrl + '\'' +
                ", isSandbox=" + isSandbox +
                ", isActive=" + isActive +
                // Deliberately excluding sensitive fields like API key and secret
                '}';
    }
}