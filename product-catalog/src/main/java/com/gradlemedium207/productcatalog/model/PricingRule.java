package com.gradlemedium207.productcatalog.model;

import com.gradlemedium207.common.entity.BaseEntity;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entity for defining product pricing rules and strategies.
 * 
 * This class represents various types of pricing rules that can be applied to products,
 * including discounts, markups, bulk discounts, etc. Each rule can be configured with
 * specific parameters such as discount percentage, fixed discount amount, minimum quantity,
 * and validity period.
 * 
 * The class extends BaseEntity to inherit common fields like id, createdDate, updatedDate,
 * version, createdBy, and updatedBy.
 */
@Entity
@Table(name = "pricing_rules")
public class PricingRule extends BaseEntity {

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(name = "rule_name", nullable = false)
    private String ruleName;

    @Column(name = "rule_type", nullable = false)
    private String ruleType;

    @Column(name = "discount_percentage", precision = 10, scale = 2)
    private BigDecimal discountPercentage;

    @Column(name = "discount_amount", precision = 10, scale = 2)
    private BigDecimal discountAmount;

    @Column(name = "minimum_quantity")
    private Integer minimumQuantity;

    @Column(name = "valid_from")
    private LocalDateTime validFrom;

    @Column(name = "valid_to")
    private LocalDateTime validTo;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    /**
     * Default constructor for JPA
     */
    public PricingRule() {
        // Default constructor required by JPA
    }

    /**
     * Constructor with essential pricing rule fields
     * 
     * @param product Associated product
     * @param ruleName Pricing rule name
     * @param ruleType Rule type (DISCOUNT, MARKUP, BULK_DISCOUNT, etc.)
     */
    public PricingRule(Product product, String ruleName, String ruleType) {
        this.product = product;
        this.ruleName = ruleName;
        this.ruleType = ruleType;
    }

    /**
     * Get pricing rule ID
     * 
     * @return The pricing rule ID
     */
    @Override
    public Long getId() {
        return super.getId();
    }

    /**
     * Get associated product
     * 
     * @return The associated product
     */
    public Product getProduct() {
        return product;
    }

    /**
     * Set associated product
     * 
     * @param product The associated product
     */
    public void setProduct(Product product) {
        this.product = product;
    }

    /**
     * Get rule name
     * 
     * @return The rule name
     */
    public String getRuleName() {
        return ruleName;
    }

    /**
     * Set rule name
     * 
     * @param ruleName The rule name
     */
    public void setRuleName(String ruleName) {
        this.ruleName = ruleName;
    }

    /**
     * Get rule type
     * 
     * @return The rule type
     */
    public String getRuleType() {
        return ruleType;
    }

    /**
     * Set rule type
     * 
     * @param ruleType The rule type
     */
    public void setRuleType(String ruleType) {
        this.ruleType = ruleType;
    }

    /**
     * Get discount percentage
     * 
     * @return The discount percentage
     */
    public BigDecimal getDiscountPercentage() {
        return discountPercentage;
    }

    /**
     * Set discount percentage
     * 
     * @param discountPercentage The discount percentage
     */
    public void setDiscountPercentage(BigDecimal discountPercentage) {
        // Validate percentage is not negative and not greater than 100
        if (discountPercentage != null && 
            (discountPercentage.compareTo(BigDecimal.ZERO) < 0 || 
             discountPercentage.compareTo(new BigDecimal("100")) > 0)) {
            throw new IllegalArgumentException("Discount percentage must be between 0 and 100");
        }
        this.discountPercentage = discountPercentage;
    }

    /**
     * Get fixed discount amount
     * 
     * @return The fixed discount amount
     */
    public BigDecimal getDiscountAmount() {
        return discountAmount;
    }

    /**
     * Set fixed discount amount
     * 
     * @param discountAmount The fixed discount amount
     */
    public void setDiscountAmount(BigDecimal discountAmount) {
        // Validate discount amount is not negative
        if (discountAmount != null && discountAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Discount amount cannot be negative");
        }
        this.discountAmount = discountAmount;
    }

    /**
     * Get minimum quantity for rule application
     * 
     * @return The minimum quantity
     */
    public Integer getMinimumQuantity() {
        return minimumQuantity;
    }

    /**
     * Set minimum quantity for rule application
     * 
     * @param minimumQuantity The minimum quantity
     */
    public void setMinimumQuantity(Integer minimumQuantity) {
        this.minimumQuantity = minimumQuantity;
    }

    /**
     * Get rule valid from date
     * 
     * @return The rule valid from date
     */
    public LocalDateTime getValidFrom() {
        return validFrom;
    }

    /**
     * Set rule valid from date
     * 
     * @param validFrom The rule valid from date
     */
    public void setValidFrom(LocalDateTime validFrom) {
        this.validFrom = validFrom;
    }

    /**
     * Get rule valid to date
     * 
     * @return The rule valid to date
     */
    public LocalDateTime getValidTo() {
        return validTo;
    }

    /**
     * Set rule valid to date
     * 
     * @param validTo The rule valid to date
     */
    public void setValidTo(LocalDateTime validTo) {
        this.validTo = validTo;
    }

    /**
     * Get rule active status
     * 
     * @return The rule active status
     */
    public Boolean getIsActive() {
        return isActive;
    }

    /**
     * Set rule active status
     * 
     * @param isActive The rule active status
     */
    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    /**
     * Calculate discounted price based on rule
     * 
     * This method applies the pricing rule to calculate the discounted price
     * for a given original price and quantity.
     * 
     * @param originalPrice Original product price
     * @param quantity Product quantity
     * @return Calculated discounted price
     */
    public BigDecimal calculateDiscountedPrice(BigDecimal originalPrice, Integer quantity) {
        // Return original price if rule is not applicable or valid
        if (!isRuleApplicable(quantity) || !isRuleValid()) {
            return originalPrice;
        }

        BigDecimal discountedPrice = originalPrice;
        
        // Apply the pricing rule based on rule type
        switch (ruleType) {
            case "DISCOUNT":
                if (discountPercentage != null) {
                    BigDecimal discountFactor = BigDecimal.ONE.subtract(discountPercentage.divide(new BigDecimal("100")));
                    discountedPrice = originalPrice.multiply(discountFactor);
                }
                break;
                
            case "FIXED_DISCOUNT":
                if (discountAmount != null) {
                    discountedPrice = originalPrice.subtract(discountAmount);
                    // Ensure price is not negative
                    if (discountedPrice.compareTo(BigDecimal.ZERO) < 0) {
                        discountedPrice = BigDecimal.ZERO;
                    }
                }
                break;
                
            case "BULK_DISCOUNT":
                if (discountPercentage != null && minimumQuantity != null && quantity >= minimumQuantity) {
                    BigDecimal discountFactor = BigDecimal.ONE.subtract(discountPercentage.divide(new BigDecimal("100")));
                    discountedPrice = originalPrice.multiply(discountFactor);
                }
                break;
                
            case "MARKUP":
                if (discountPercentage != null) {
                    BigDecimal markupFactor = BigDecimal.ONE.add(discountPercentage.divide(new BigDecimal("100")));
                    discountedPrice = originalPrice.multiply(markupFactor);
                }
                break;
                
            // TODO: Implement other pricing rule types like TIERED_DISCOUNT, BUNDLE_PRICING, etc.
            
            default:
                // Use original price if rule type is not recognized
                break;
        }
        
        // Round to 2 decimal places
        return discountedPrice.setScale(2, BigDecimal.ROUND_HALF_UP);
    }

    /**
     * Check if rule is applicable for given quantity
     * 
     * @param quantity Product quantity
     * @return true if rule is applicable, false otherwise
     */
    public boolean isRuleApplicable(Integer quantity) {
        // Rule is applicable if minimum quantity is null or quantity is greater than or equal to minimum quantity
        return isActive && 
               (minimumQuantity == null || 
                (quantity != null && quantity >= minimumQuantity));
    }

    /**
     * Check if rule is currently valid based on valid from/to dates
     * 
     * @return true if rule is valid, false otherwise
     */
    public boolean isRuleValid() {
        LocalDateTime now = LocalDateTime.now();
        
        // Rule is valid if active and within validity period
        return isActive && 
               (validFrom == null || !now.isBefore(validFrom)) && 
               (validTo == null || !now.isAfter(validTo));
    }

    @Override
    public String toString() {
        return "PricingRule{" +
                "id=" + getId() +
                ", product=" + (product != null ? product.getSku() : "null") +
                ", ruleName='" + ruleName + '\'' +
                ", ruleType='" + ruleType + '\'' +
                ", discountPercentage=" + discountPercentage +
                ", discountAmount=" + discountAmount +
                ", minimumQuantity=" + minimumQuantity +
                ", validFrom=" + validFrom +
                ", validTo=" + validTo +
                ", isActive=" + isActive +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        
        PricingRule that = (PricingRule) o;
        return getId() != null && getId().equals(that.getId());
    }

    @Override
    public int hashCode() {
        return getId() != null ? getId().hashCode() : super.hashCode();
    }
}