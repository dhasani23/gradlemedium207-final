package com.gradlemedium207.productcatalog.dto;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * Data transfer object for product variant information.
 * Used to represent different variations of a product with specific attributes.
 */
public class ProductVariantDto {

    private Long id;
    private Long productId;
    private String variantName;
    private String sku;
    private BigDecimal price;
    private Map<String, String> attributes;
    private Integer stockQuantity;

    /**
     * Default constructor
     */
    public ProductVariantDto() {
        this.attributes = new HashMap<>();
    }

    /**
     * Constructor with essential fields
     * 
     * @param id Variant ID
     * @param productId Associated product ID
     * @param variantName Variant name
     * @param price Variant price
     */
    public ProductVariantDto(Long id, Long productId, String variantName, BigDecimal price) {
        this();
        this.id = id;
        this.productId = productId;
        this.variantName = variantName;
        this.price = price;
    }

    /**
     * Get variant ID
     * 
     * @return The variant ID
     */
    public Long getId() {
        return id;
    }

    /**
     * Set variant ID
     * 
     * @param id The variant ID to set
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Get associated product ID
     * 
     * @return The product ID
     */
    public Long getProductId() {
        return productId;
    }

    /**
     * Set associated product ID
     * 
     * @param productId The product ID to set
     */
    public void setProductId(Long productId) {
        this.productId = productId;
    }

    /**
     * Get variant name
     * 
     * @return The variant name
     */
    public String getVariantName() {
        return variantName;
    }

    /**
     * Set variant name
     * 
     * @param variantName The variant name to set
     */
    public void setVariantName(String variantName) {
        this.variantName = variantName;
    }

    /**
     * Get variant SKU
     * 
     * @return The SKU
     */
    public String getSku() {
        return sku;
    }

    /**
     * Set variant SKU
     * 
     * @param sku The SKU to set
     */
    public void setSku(String sku) {
        this.sku = sku;
    }

    /**
     * Get variant price
     * 
     * @return The price
     */
    public BigDecimal getPrice() {
        return price;
    }

    /**
     * Set variant price
     * 
     * @param price The price to set
     */
    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    /**
     * Get variant attributes
     * 
     * @return Map of attribute names to values
     */
    public Map<String, String> getAttributes() {
        return attributes;
    }

    /**
     * Set variant attributes
     * 
     * @param attributes Map of attribute names to values
     */
    public void setAttributes(Map<String, String> attributes) {
        this.attributes = attributes;
    }

    /**
     * Get stock quantity
     * 
     * @return The stock quantity
     */
    public Integer getStockQuantity() {
        return stockQuantity;
    }

    /**
     * Set stock quantity
     * 
     * @param stockQuantity The stock quantity to set
     */
    public void setStockQuantity(Integer stockQuantity) {
        this.stockQuantity = stockQuantity;
    }

    /**
     * Add a single attribute to the variant
     * 
     * @param name Attribute name
     * @param value Attribute value
     */
    public void addAttribute(String name, String value) {
        if (this.attributes == null) {
            this.attributes = new HashMap<>();
        }
        this.attributes.put(name, value);
    }

    /**
     * Check if variant has specific attribute
     * 
     * @param attributeName The attribute name to check
     * @return true if attribute exists, false otherwise
     */
    public boolean hasAttribute(String attributeName) {
        return attributes != null && attributes.containsKey(attributeName);
    }

    /**
     * Get attribute value by name
     * 
     * @param attributeName The attribute name
     * @return The attribute value or null if not found
     */
    public String getAttributeValue(String attributeName) {
        if (attributes != null) {
            return attributes.get(attributeName);
        }
        return null;
    }

    /**
     * Check if variant is in stock
     * 
     * @return true if stock quantity > 0, false otherwise
     */
    public boolean isInStock() {
        return stockQuantity != null && stockQuantity > 0;
    }

    @Override
    public String toString() {
        return "ProductVariantDto{" +
                "id=" + id +
                ", productId=" + productId +
                ", variantName='" + variantName + '\'' +
                ", sku='" + sku + '\'' +
                ", price=" + price +
                ", attributeCount=" + (attributes != null ? attributes.size() : 0) +
                ", stockQuantity=" + stockQuantity +
                '}';
    }
}