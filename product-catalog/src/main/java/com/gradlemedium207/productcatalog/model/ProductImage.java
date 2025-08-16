package com.gradlemedium207.productcatalog.model;

import com.gradlemedium207.common.model.BaseEntity;

import javax.persistence.*;

/**
 * Entity for storing product images and their metadata.
 * 
 * This entity represents a product image with metadata like URL, alternative text,
 * primary flag, and sort order for controlling display priority.
 * It extends BaseEntity to inherit common fields like id, createdDate, updatedDate,
 * version, createdBy, and updatedBy.
 */
@Entity
@Table(name = "product_images")
public class ProductImage extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;
    
    @Column(name = "image_url", nullable = false)
    private String imageUrl;
    
    @Column(name = "alt_text")
    private String altText;
    
    @Column(name = "is_primary")
    private Boolean isPrimary = false;
    
    @Column(name = "sort_order")
    private Integer sortOrder = 0;

    /**
     * Default constructor for JPA
     */
    public ProductImage() {
        // Default constructor required by JPA
    }

    /**
     * Constructor with essential product image fields
     * 
     * @param product Associated product
     * @param imageUrl Image URL
     */
    public ProductImage(Product product, String imageUrl) {
        this.product = product;
        this.imageUrl = imageUrl;
    }

    /**
     * Constructor with all product image fields
     * 
     * @param product Associated product
     * @param imageUrl Image URL
     * @param altText Alternative text for image
     * @param isPrimary Flag indicating if this is the primary image
     * @param sortOrder Image sort order
     */
    public ProductImage(Product product, String imageUrl, String altText, Boolean isPrimary, Integer sortOrder) {
        this.product = product;
        this.imageUrl = imageUrl;
        this.altText = altText;
        this.isPrimary = isPrimary;
        this.sortOrder = sortOrder;
    }

    /**
     * Get image ID
     * 
     * @return The image ID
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
     * @param product The product to associate with this image
     */
    public void setProduct(Product product) {
        this.product = product;
    }

    /**
     * Get image URL
     * 
     * @return The image URL
     */
    public String getImageUrl() {
        return imageUrl;
    }

    /**
     * Set image URL
     * 
     * @param imageUrl The image URL
     */
    public void setImageUrl(String imageUrl) {
        if (imageUrl == null || imageUrl.trim().isEmpty()) {
            throw new IllegalArgumentException("Image URL cannot be empty");
        }
        this.imageUrl = imageUrl;
    }

    /**
     * Get alternative text for image
     * 
     * @return The alternative text
     */
    public String getAltText() {
        return altText;
    }

    /**
     * Set alternative text for image
     * 
     * @param altText The alternative text
     */
    public void setAltText(String altText) {
        this.altText = altText;
    }

    /**
     * Check if this is the primary image
     * 
     * @return True if this is the primary image, false otherwise
     */
    public Boolean getIsPrimary() {
        return isPrimary;
    }

    /**
     * Set primary image status
     * 
     * @param isPrimary Flag indicating if this is the primary image
     */
    public void setIsPrimary(Boolean isPrimary) {
        this.isPrimary = isPrimary != null ? isPrimary : false;
    }

    /**
     * Get image sort order
     * 
     * @return The image sort order
     */
    public Integer getSortOrder() {
        return sortOrder;
    }

    /**
     * Set image sort order
     * 
     * @param sortOrder The image sort order
     */
    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder != null ? sortOrder : 0;
    }

    /**
     * Validates the image format based on file extension in the URL
     * 
     * @return True if the image format is valid, false otherwise
     */
    public boolean isValidImageFormat() {
        if (imageUrl == null || imageUrl.trim().isEmpty()) {
            return false;
        }
        
        // Extract file extension from URL
        String lowerUrl = imageUrl.toLowerCase();
        // FIXME: This is a simple implementation and might not work for all URL formats
        // Should implement a more robust URL validation and extension extraction
        
        return lowerUrl.endsWith(".jpg") || 
               lowerUrl.endsWith(".jpeg") || 
               lowerUrl.endsWith(".png") || 
               lowerUrl.endsWith(".gif") || 
               lowerUrl.endsWith(".webp") || 
               lowerUrl.endsWith(".svg");
    }
    
    /**
     * Generates a thumbnail URL from the full image URL
     * 
     * TODO: Implement a more sophisticated URL transformation based on CDN or image service capabilities
     * 
     * @return The thumbnail URL
     */
    public String generateThumbnailUrl() {
        if (imageUrl == null || imageUrl.trim().isEmpty()) {
            return null;
        }
        
        int lastDotIndex = imageUrl.lastIndexOf('.');
        if (lastDotIndex > 0) {
            String baseName = imageUrl.substring(0, lastDotIndex);
            String extension = imageUrl.substring(lastDotIndex);
            return baseName + "-thumb" + extension;
        }
        
        return imageUrl + "-thumb";
    }

    @Override
    public String toString() {
        return "ProductImage{" +
                "id=" + getId() +
                ", productId=" + (product != null ? product.getId() : "null") +
                ", imageUrl='" + imageUrl + '\'' +
                ", isPrimary=" + isPrimary +
                ", sortOrder=" + sortOrder +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        
        ProductImage that = (ProductImage) o;
        
        // Use ID for equality if available
        if (getId() != null && that.getId() != null) {
            return getId().equals(that.getId());
        }
        
        // Otherwise compare product and imageUrl
        if (product != null ? !product.equals(that.product) : that.product != null) return false;
        return imageUrl != null ? imageUrl.equals(that.imageUrl) : that.imageUrl == null;
    }

    @Override
    public int hashCode() {
        // Use ID for hash code if available
        if (getId() != null) {
            return getId().hashCode();
        }
        
        // Otherwise use product and imageUrl
        int result = product != null ? product.hashCode() : 0;
        result = 31 * result + (imageUrl != null ? imageUrl.hashCode() : 0);
        return result;
    }
}