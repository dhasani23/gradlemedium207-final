package com.gradlemedium207.productcatalog.dto;

import java.io.Serializable;
import java.util.Objects;

/**
 * Data transfer object for product image information.
 * This class represents image metadata associated with products in the catalog.
 * 
 * @author gradlemedium207
 * @version 1.0
 */
public class ProductImageDto implements Serializable {
    
    private static final long serialVersionUID = 1784563298713495L;
    
    private Long id;
    private Long productId;
    private String imageUrl;
    private String altText;
    private Boolean isPrimary;
    private Integer sortOrder;
    
    /**
     * Default constructor
     */
    public ProductImageDto() {
        // Default constructor required for serialization/deserialization
    }
    
    /**
     * Parameterized constructor with all fields
     * 
     * @param id Image ID
     * @param productId Associated product ID
     * @param imageUrl Image URL
     * @param altText Alternative text for image
     * @param isPrimary Is this the primary image
     * @param sortOrder Image sort order
     */
    public ProductImageDto(Long id, Long productId, String imageUrl, String altText, Boolean isPrimary, Integer sortOrder) {
        this.id = id;
        this.productId = productId;
        this.imageUrl = imageUrl;
        this.altText = altText;
        this.isPrimary = isPrimary;
        this.sortOrder = sortOrder;
    }

    /**
     * Get image ID
     * 
     * @return the image ID
     */
    public Long getId() {
        return id;
    }

    /**
     * Set image ID
     * 
     * @param id the image ID to set
     */
    public void setId(Long id) {
        this.id = id;
    }
    
    /**
     * Get associated product ID
     * 
     * @return the product ID
     */
    public Long getProductId() {
        return productId;
    }
    
    /**
     * Set associated product ID
     * 
     * @param productId the product ID to set
     */
    public void setProductId(Long productId) {
        this.productId = productId;
    }

    /**
     * Get image URL
     * 
     * @return the image URL
     */
    public String getImageUrl() {
        return imageUrl;
    }

    /**
     * Set image URL
     * 
     * @param imageUrl the image URL to set
     */
    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
    
    /**
     * Get alternative text for image
     * 
     * @return the alternative text
     */
    public String getAltText() {
        return altText;
    }
    
    /**
     * Set alternative text for image
     * 
     * @param altText the alternative text to set
     */
    public void setAltText(String altText) {
        this.altText = altText;
    }

    /**
     * Check if this is the primary image
     * 
     * @return true if this is the primary image, false otherwise
     */
    public Boolean getIsPrimary() {
        return isPrimary;
    }

    /**
     * Set primary image status
     * 
     * @param isPrimary the primary image status to set
     */
    public void setIsPrimary(Boolean isPrimary) {
        this.isPrimary = isPrimary;
    }
    
    /**
     * Get image sort order
     * 
     * @return the sort order
     */
    public Integer getSortOrder() {
        return sortOrder;
    }
    
    /**
     * Set image sort order
     * 
     * @param sortOrder the sort order to set
     */
    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }
    
    /**
     * Compares this ProductImageDto to the specified object.
     * 
     * @param o the object to compare with
     * @return true if the objects are the same, false otherwise
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        
        ProductImageDto that = (ProductImageDto) o;
        
        return Objects.equals(id, that.id) &&
               Objects.equals(productId, that.productId) &&
               Objects.equals(imageUrl, that.imageUrl) &&
               Objects.equals(altText, that.altText) &&
               Objects.equals(isPrimary, that.isPrimary) &&
               Objects.equals(sortOrder, that.sortOrder);
    }
    
    /**
     * Returns a hash code value for this ProductImageDto.
     * 
     * @return a hash code value for this object
     */
    @Override
    public int hashCode() {
        return Objects.hash(id, productId, imageUrl, altText, isPrimary, sortOrder);
    }
    
    /**
     * Returns a string representation of the ProductImageDto.
     * 
     * @return a string representation of the object
     */
    @Override
    public String toString() {
        return "ProductImageDto{" +
                "id=" + id +
                ", productId=" + productId +
                ", imageUrl='" + imageUrl + '\'' +
                ", altText='" + altText + '\'' +
                ", isPrimary=" + isPrimary +
                ", sortOrder=" + sortOrder +
                '}';
    }
    
    // TODO: Add validation logic for image URL format
    
    // TODO: Add conversion methods for API response formatting if needed
    
    /**
     * Builder pattern implementation for ProductImageDto
     */
    public static class Builder {
        private Long id;
        private Long productId;
        private String imageUrl;
        private String altText;
        private Boolean isPrimary;
        private Integer sortOrder;
        
        public Builder withId(Long id) {
            this.id = id;
            return this;
        }
        
        public Builder withProductId(Long productId) {
            this.productId = productId;
            return this;
        }
        
        public Builder withImageUrl(String imageUrl) {
            this.imageUrl = imageUrl;
            return this;
        }
        
        public Builder withAltText(String altText) {
            this.altText = altText;
            return this;
        }
        
        public Builder withIsPrimary(Boolean isPrimary) {
            this.isPrimary = isPrimary;
            return this;
        }
        
        public Builder withSortOrder(Integer sortOrder) {
            this.sortOrder = sortOrder;
            return this;
        }
        
        public ProductImageDto build() {
            return new ProductImageDto(id, productId, imageUrl, altText, isPrimary, sortOrder);
        }
    }
}