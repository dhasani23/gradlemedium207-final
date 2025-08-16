package com.gradlemedium207.productcatalog.model;

import com.gradlemedium207.common.entity.BaseEntity;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

/**
 * Core product entity representing a product in the catalog with all basic information.
 * 
 * This entity extends BaseEntity to inherit common fields like id, createdDate, updatedDate,
 * version, createdBy, and updatedBy.
 */
@Entity
@Table(name = "products")
public class Product extends BaseEntity {

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "description", length = 1000)
    private String description;

    @Column(name = "sku", nullable = false, unique = true)
    private String sku;

    @Column(name = "price", nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "category_id")
    private Category category;

    @Column(name = "brand")
    private String brand;

    @Column(name = "weight")
    private Double weight;

    @Column(name = "dimensions")
    private String dimensions;

    @Column(name = "is_active")
    private Boolean isActive = true;

    @Column(name = "image_url")
    private String imageUrl;

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ProductAttribute> attributes = new HashSet<>();

    /**
     * Default constructor for JPA
     */
    public Product() {
        // Default constructor required by JPA
    }

    /**
     * Constructor with essential product fields
     * 
     * @param name Product name
     * @param sku Product SKU (Stock Keeping Unit)
     * @param price Product price
     */
    public Product(String name, String sku, BigDecimal price) {
        this.name = name;
        this.sku = sku;
        this.price = price;
    }

    /**
     * Get product ID
     * 
     * @return The product ID
     */
    @Override
    public Long getId() {
        return super.getId();
    }

    /**
     * Set product ID
     * 
     * @param id The product ID
     */
    @Override
    public void setId(Long id) {
        super.setId(id);
    }

    /**
     * Get product name
     * 
     * @return The product name
     */
    public String getName() {
        return name;
    }

    /**
     * Set product name
     * 
     * @param name The product name
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Get product price
     * 
     * @return The product price
     */
    public BigDecimal getPrice() {
        return price;
    }

    /**
     * Set product price
     * 
     * @param price The product price
     */
    public void setPrice(BigDecimal price) {
        // Validate price is not negative
        if (price != null && price.compareTo(BigDecimal.ZERO) < 0) {
            // FIXME: Should throw a proper validation exception instead of IllegalArgumentException
            throw new IllegalArgumentException("Product price cannot be negative");
        }
        this.price = price;
    }

    /**
     * Get product category
     * 
     * @return The product category
     */
    public Category getCategory() {
        return category;
    }

    /**
     * Set product category
     * 
     * @param category The product category
     */
    public void setCategory(Category category) {
        this.category = category;
    }

    /**
     * Get product description
     * 
     * @return The product description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Set product description
     * 
     * @param description The product description
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Get product SKU (Stock Keeping Unit)
     * 
     * @return The product SKU
     */
    public String getSku() {
        return sku;
    }

    /**
     * Set product SKU (Stock Keeping Unit)
     * 
     * @param sku The product SKU
     */
    public void setSku(String sku) {
        this.sku = sku;
    }

    /**
     * Get product brand
     * 
     * @return The product brand
     */
    public String getBrand() {
        return brand;
    }

    /**
     * Set product brand
     * 
     * @param brand The product brand
     */
    public void setBrand(String brand) {
        this.brand = brand;
    }

    /**
     * Get product weight
     * 
     * @return The product weight
     */
    public Double getWeight() {
        return weight;
    }

    /**
     * Set product weight
     * 
     * @param weight The product weight
     */
    public void setWeight(Double weight) {
        this.weight = weight;
    }

    /**
     * Get product dimensions
     * 
     * @return The product dimensions
     */
    public String getDimensions() {
        return dimensions;
    }

    /**
     * Set product dimensions
     * 
     * @param dimensions The product dimensions
     */
    public void setDimensions(String dimensions) {
        this.dimensions = dimensions;
    }

    /**
     * Check if product is active
     * 
     * @return True if product is active, false otherwise
     */
    public Boolean getIsActive() {
        return isActive;
    }

    /**
     * Set product active status
     * 
     * @param isActive Product active status
     */
    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    /**
     * Set product active status - alias for setIsActive
     * 
     * @param active Product active status
     */
    public void setActive(Boolean active) {
        this.isActive = active;
    }

    /**
     * Get product image URL
     * 
     * @return The product image URL
     */
    public String getImageUrl() {
        return imageUrl;
    }

    /**
     * Set product image URL
     * 
     * @param imageUrl The product image URL
     */
    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    /**
     * Get product attributes
     * 
     * @return Set of product attributes
     */
    public Set<ProductAttribute> getAttributes() {
        return attributes;
    }

    /**
     * Set product attributes
     * 
     * @param attributes Set of product attributes
     */
    public void setAttributes(Set<ProductAttribute> attributes) {
        this.attributes = attributes;
    }

    /**
     * Add a product attribute
     * 
     * @param attribute The product attribute to add
     * @return This product instance for method chaining
     */
    public Product addAttribute(ProductAttribute attribute) {
        if (attribute != null) {
            attribute.setProduct(this);
            attributes.add(attribute);
        }
        return this;
    }

    /**
     * Remove a product attribute
     * 
     * @param attribute The product attribute to remove
     * @return This product instance for method chaining
     */
    public Product removeAttribute(ProductAttribute attribute) {
        if (attribute != null) {
            attributes.remove(attribute);
            attribute.setProduct(null);
        }
        return this;
    }

    /**
     * Helper method to calculate product discounted price
     * 
     * TODO: Implement discount calculation logic based on pricing rules
     * 
     * @param discountPercentage The discount percentage
     * @return The discounted price
     */
    public BigDecimal calculateDiscountedPrice(double discountPercentage) {
        if (discountPercentage < 0 || discountPercentage > 100) {
            throw new IllegalArgumentException("Discount percentage must be between 0 and 100");
        }
        
        if (price == null) {
            return BigDecimal.ZERO;
        }
        
        BigDecimal discount = price.multiply(BigDecimal.valueOf(discountPercentage / 100.0));
        return price.subtract(discount).setScale(2, BigDecimal.ROUND_HALF_UP);
    }

    @Override
    public String toString() {
        return "Product{" +
                "id=" + getId() +
                ", name='" + name + '\'' +
                ", sku='" + sku + '\'' +
                ", price=" + price +
                ", category=" + (category != null ? category.getName() : "null") +
                ", brand='" + brand + '\'' +
                ", isActive=" + isActive +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        
        Product product = (Product) o;
        
        // If SKU is present, use it for equality comparison
        if (sku != null && product.sku != null) {
            return sku.equals(product.sku);
        }
        
        // Fall back to ID comparison if available
        return getId() != null && getId().equals(product.getId());
    }

    @Override
    public int hashCode() {
        // Use SKU for hash code if available
        if (sku != null) {
            return sku.hashCode();
        }
        
        // Fall back to ID for hash code if available
        return getId() != null ? getId().hashCode() : super.hashCode();
    }
}