package com.gradlemedium207.productcatalog.model;

import com.gradlemedium207.common.model.BaseEntity;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * Entity representing product variants with different properties like size, color, etc.
 * 
 * Product variants allow a single product to have multiple variations with different
 * attributes, prices, and inventory levels. Each variant has its own SKU and can track
 * separate inventory quantities.
 * 
 * This entity extends BaseEntity to inherit common fields like id, createdDate, updatedDate,
 * version, createdBy, and updatedBy.
 */
@Entity
@Table(name = "product_variants")
public class ProductVariant extends BaseEntity {

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;
    
    @Column(name = "variant_name", nullable = false)
    private String variantName;
    
    @Column(name = "sku", nullable = false, unique = true)
    private String sku;
    
    @Column(name = "price", nullable = false, precision = 10, scale = 2)
    private BigDecimal price;
    
    @ElementCollection
    @CollectionTable(
        name = "product_variant_attributes",
        joinColumns = @JoinColumn(name = "variant_id")
    )
    @MapKeyColumn(name = "attribute_name")
    @Column(name = "attribute_value")
    private Map<String, String> attributes = new HashMap<>();
    
    @Column(name = "stock_quantity")
    private Integer stockQuantity;

    /**
     * Default constructor for JPA
     */
    public ProductVariant() {
        // Default constructor required by JPA
    }
    
    /**
     * Constructor with essential variant fields
     * 
     * @param product Associated product
     * @param variantName Variant name
     * @param sku Variant SKU (Stock Keeping Unit)
     * @param price Variant price
     */
    public ProductVariant(Product product, String variantName, String sku, BigDecimal price) {
        this.product = product;
        this.variantName = variantName;
        this.sku = sku;
        this.price = price;
        this.stockQuantity = 0;
    }

    /**
     * Get variant ID
     * 
     * @return The variant ID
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
     * @param variantName The variant name
     */
    public void setVariantName(String variantName) {
        this.variantName = variantName;
    }

    /**
     * Get variant SKU (Stock Keeping Unit)
     * 
     * @return The variant SKU
     */
    public String getSku() {
        return sku;
    }

    /**
     * Set variant SKU (Stock Keeping Unit)
     * 
     * @param sku The variant SKU
     */
    public void setSku(String sku) {
        this.sku = sku;
    }

    /**
     * Get variant price
     * 
     * @return The variant price
     */
    public BigDecimal getPrice() {
        return price;
    }

    /**
     * Set variant price
     * 
     * @param price The variant price
     */
    public void setPrice(BigDecimal price) {
        // Validate price is not negative
        if (price != null && price.compareTo(BigDecimal.ZERO) < 0) {
            // FIXME: Should throw a proper validation exception instead of IllegalArgumentException
            throw new IllegalArgumentException("Variant price cannot be negative");
        }
        this.price = price;
    }

    /**
     * Get variant attributes
     * 
     * @return Map of variant attributes (e.g., size, color)
     */
    public Map<String, String> getAttributes() {
        return attributes;
    }

    /**
     * Set variant attributes
     * 
     * @param attributes Map of variant attributes (e.g., size, color)
     */
    public void setAttributes(Map<String, String> attributes) {
        this.attributes = attributes != null ? attributes : new HashMap<>();
    }

    /**
     * Get stock quantity for this variant
     * 
     * @return The stock quantity
     */
    public Integer getStockQuantity() {
        return stockQuantity;
    }

    /**
     * Set stock quantity for this variant
     * 
     * @param stockQuantity The stock quantity
     */
    public void setStockQuantity(Integer stockQuantity) {
        this.stockQuantity = stockQuantity;
    }
    
    /**
     * Add a single attribute to the variant's attribute map
     * 
     * @param name The attribute name (e.g., "size", "color")
     * @param value The attribute value (e.g., "XL", "Red")
     * @return This variant instance for method chaining
     */
    public ProductVariant addAttribute(String name, String value) {
        if (name != null && value != null) {
            this.attributes.put(name, value);
        }
        return this;
    }
    
    /**
     * Remove a single attribute from the variant's attribute map
     * 
     * @param name The attribute name to remove
     * @return This variant instance for method chaining
     */
    public ProductVariant removeAttribute(String name) {
        if (name != null) {
            this.attributes.remove(name);
        }
        return this;
    }
    
    /**
     * Check if variant has available stock
     * 
     * @return True if stock is available (greater than zero)
     */
    public boolean isInStock() {
        return stockQuantity != null && stockQuantity > 0;
    }
    
    /**
     * Calculate price difference from base product price
     * 
     * @return The price difference (may be negative if variant is cheaper)
     */
    public BigDecimal calculatePriceDifference() {
        if (product == null || product.getPrice() == null || price == null) {
            return BigDecimal.ZERO;
        }
        
        return price.subtract(product.getPrice());
    }

    /**
     * Decrease stock quantity by the specified amount
     * 
     * @param quantity Amount to decrease
     * @return True if there was enough stock, false otherwise
     * @throws IllegalArgumentException if quantity is negative
     */
    public boolean decreaseStock(int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity to decrease must be positive");
        }
        
        if (stockQuantity == null || stockQuantity < quantity) {
            return false;
        }
        
        stockQuantity -= quantity;
        return true;
    }
    
    /**
     * Increase stock quantity by the specified amount
     * 
     * @param quantity Amount to increase
     * @throws IllegalArgumentException if quantity is negative
     */
    public void increaseStock(int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity to increase must be positive");
        }
        
        if (stockQuantity == null) {
            stockQuantity = 0;
        }
        
        stockQuantity += quantity;
    }

    @Override
    public String toString() {
        return "ProductVariant{" +
                "id=" + getId() +
                ", productId=" + (product != null ? product.getId() : "null") +
                ", variantName='" + variantName + '\'' +
                ", sku='" + sku + '\'' +
                ", price=" + price +
                ", stockQuantity=" + stockQuantity +
                ", attributes=" + attributes +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        
        ProductVariant that = (ProductVariant) o;
        
        // Use SKU for equality if available
        if (sku != null && that.sku != null) {
            return sku.equals(that.sku);
        }
        
        return getId() != null && getId().equals(that.getId());
    }

    @Override
    public int hashCode() {
        // Use SKU for hash code if available
        if (sku != null) {
            return sku.hashCode();
        }
        
        return getId() != null ? getId().hashCode() : super.hashCode();
    }
}