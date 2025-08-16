package com.gradlemedium207.productcatalog.dto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Data transfer object for product information.
 * Used for transferring product data between layers and in API responses.
 */
public class ProductDto {

    private Long id;
    private String name;
    private String description;
    private String sku;
    private BigDecimal price;
    private CategoryDto category;
    private String brand;
    private Double weight;
    private String dimensions;
    private Boolean isActive;
    private List<ProductAttributeDto> attributes;
    private Integer stockQuantity;
    private Integer availableQuantity;
    // Additional fields for ProductDto
    private java.time.LocalDateTime updatedDate;
    private Integer reservedQuantity;
    private Integer reorderLevel;
    private Boolean backordered;
    private String imageUrl;
    private Boolean active;
    private Double averageRating;
    private Integer reviewCount;

    /**
     * Default constructor
     */
    public ProductDto() {
        this.attributes = new ArrayList<>();
        this.isActive = true;
        this.active = true;
        this.averageRating = 0.0;
        this.reviewCount = 0;
        this.stockQuantity = 0;
        this.availableQuantity = 0;
    }

    /**
     * Constructor with essential fields
     * 
     * @param id Product ID
     * @param name Product name
     * @param price Product price
     */
    public ProductDto(Long id, String name, BigDecimal price) {
        this();
        this.id = id;
        this.name = name;
        this.price = price;
    }

    /**
     * Get product ID
     * 
     * @return The product ID
     */
    public Long getId() {
        return id;
    }

    /**
     * Set product ID
     * 
     * @param id The product ID to set
     */
    public void setId(Long id) {
        this.id = id;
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
     * @param name The product name to set
     */
    public void setName(String name) {
        this.name = name;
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
     * @param description The product description to set
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Get Stock Keeping Unit identifier
     * 
     * @return The SKU
     */
    public String getSku() {
        return sku;
    }

    /**
     * Set Stock Keeping Unit identifier
     * 
     * @param sku The SKU to set
     */
    public void setSku(String sku) {
        this.sku = sku;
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
     * @param price The product price to set
     */
    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    /**
     * Get product category
     * 
     * @return The product category
     */
    public CategoryDto getCategory() {
        return category;
    }

    /**
     * Set product category
     * 
     * @param category The product category to set
     */
    public void setCategory(CategoryDto category) {
        this.category = category;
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
     * @param brand The product brand to set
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
     * @param weight The product weight to set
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
     * @param dimensions The product dimensions to set
     */
    public void setDimensions(String dimensions) {
        this.dimensions = dimensions;
    }

    /**
     * Check if product is active
     * 
     * @return true if product is active, false otherwise
     */
    public Boolean getIsActive() {
        return isActive;
    }

    /**
     * Set product active status
     * 
     * @param isActive The active status to set
     */
    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    /**
     * Get active status (alias for getIsActive)
     * 
     * @return true if product is active, false otherwise
     */
    public Boolean getActive() {
        return isActive;
    }

    /**
     * Set active status (alias for setIsActive)
     * 
     * @param active The active status to set
     */
    public void setActive(Boolean active) {
        this.isActive = active;
    }
    
    /**
     * Get the image URL
     * 
     * @return The product image URL
     */
    public String getImageUrl() {
        return imageUrl;
    }
    
    /**
     * Set the image URL
     * 
     * @param imageUrl The product image URL to set
     */
    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
    
    /**
     * Get the stock quantity
     * 
     * @return The stock quantity
     */
    public Integer getStockQuantity() {
        return stockQuantity;
    }
    
    /**
     * Set the stock quantity
     * 
     * @param stockQuantity The stock quantity to set
     */
    public void setStockQuantity(Integer stockQuantity) {
        this.stockQuantity = stockQuantity;
    }
    
    /**
     * Get the available quantity
     * 
     * @return The available quantity
     */
    public Integer getAvailableQuantity() {
        return availableQuantity;
    }
    
    /**
     * Set the available quantity
     * 
     * @param availableQuantity The available quantity to set
     */
    public void setAvailableQuantity(Integer availableQuantity) {
        this.availableQuantity = availableQuantity;
    }

    /**
     * Get product custom attributes
     * 
     * @return The list of product attributes
     */
    public List<ProductAttributeDto> getAttributes() {
        return attributes;
    }

    /**
     * Set product custom attributes
     * 
     * @param attributes The list of product attributes to set
     */
    public void setAttributes(List<ProductAttributeDto> attributes) {
        this.attributes = attributes;
    }

    /**
     * Get average product rating
     * 
     * @return The average product rating
     */
    public Double getAverageRating() {
        return averageRating;
    }

    /**
     * Set average product rating
     * 
     * @param averageRating The average product rating to set
     */
    public void setAverageRating(Double averageRating) {
        this.averageRating = averageRating;
    }

    /**
     * Get total review count
     * 
     * @return The total review count
     */
    public Integer getReviewCount() {
        return reviewCount;
    }

    /**
     * Set total review count
     * 
     * @param reviewCount The total review count to set
     */
    public void setReviewCount(Integer reviewCount) {
        this.reviewCount = reviewCount;
    }

    /**
     * Get the reserved quantity
     *
     * @return The reserved quantity
     */
    public Integer getReservedQuantity() {
        return reservedQuantity;
    }

    /**
     * Set the reserved quantity
     *
     * @param reservedQuantity The reserved quantity to set
     */
    public void setReservedQuantity(Integer reservedQuantity) {
        this.reservedQuantity = reservedQuantity;
    }

    /**
     * Get the reorder level
     *
     * @return The reorder level
     */
    public Integer getReorderLevel() {
        return reorderLevel;
    }

    /**
     * Set the reorder level
     *
     * @param reorderLevel The reorder level to set
     */
    public void setReorderLevel(Integer reorderLevel) {
        this.reorderLevel = reorderLevel;
    }

    /**
     * Check if the product is backordered
     *
     * @return true if product is backordered, false otherwise
     */
    public Boolean getBackordered() {
        return backordered;
    }

    /**
     * Set the backordered status
     *
     * @param backordered The backordered status to set
     */
    public void setBackordered(Boolean backordered) {
        this.backordered = backordered;
    }

    /**
     * Add a product attribute
     * 
     * @param attribute The product attribute to add
     */
    public void addAttribute(ProductAttributeDto attribute) {
        if (this.attributes == null) {
            this.attributes = new ArrayList<>();
        }
        this.attributes.add(attribute);
    }

    /**
     * Find attribute by name
     * 
     * @param attributeName The attribute name to find
     * @return The attribute if found, null otherwise
     */
    public ProductAttributeDto findAttributeByName(String attributeName) {
        if (attributes != null) {
            for (ProductAttributeDto attribute : attributes) {
                if (attribute.getName().equals(attributeName)) {
                    return attribute;
                }
            }
        }
        return null;
    }

    /**
     * Check if this product has a specific category
     * 
     * @param categoryId The category ID to check
     * @return true if product has the specified category, false otherwise
     */
    public boolean hasCategory(Long categoryId) {
        return category != null && category.getId().equals(categoryId);
    }

    @Override
    public String toString() {
        return "ProductDto{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", sku='" + sku + '\'' +
                ", price=" + price +
                ", brand='" + brand + '\'' +
                ", isActive=" + isActive +
                ", attributeCount=" + (attributes != null ? attributes.size() : 0) +
                ", averageRating=" + averageRating +
                '}';
    }
}