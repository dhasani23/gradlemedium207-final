package com.gradlemedium207.productcatalog.dto;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Data transfer object for product review information.
 * Used to transfer product review data between layers without exposing the domain model.
 */
public class ProductReviewDto {

    private Long id;
    private Long productId;
    private Long userId;
    private Integer rating;
    private String reviewText;
    private Boolean isVerifiedPurchase;
    private Boolean isApproved;
    private LocalDateTime reviewDate;

    /**
     * Default constructor
     */
    public ProductReviewDto() {
        // Default constructor required for serialization/deserialization
    }

    /**
     * Constructs a ProductReviewDto with essential fields
     * 
     * @param id The review ID
     * @param productId The associated product ID
     * @param userId The user ID who wrote the review
     * @param rating The rating value (1-5)
     * @param reviewText The review text content
     */
    public ProductReviewDto(Long id, Long productId, Long userId, Integer rating, String reviewText) {
        this.id = id;
        this.productId = productId;
        this.userId = userId;
        this.rating = rating;
        this.reviewText = reviewText;
    }

    /**
     * Get the review ID
     * 
     * @return The review ID
     */
    public Long getId() {
        return id;
    }

    /**
     * Set the review ID
     * 
     * @param id The review ID to set
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Get the product ID associated with this review
     * 
     * @return The product ID
     */
    public Long getProductId() {
        return productId;
    }

    /**
     * Set the product ID for this review
     * 
     * @param productId The product ID to set
     */
    public void setProductId(Long productId) {
        this.productId = productId;
    }

    /**
     * Get the user ID of the reviewer
     * 
     * @return The user ID
     */
    public Long getUserId() {
        return userId;
    }

    /**
     * Set the user ID of the reviewer
     * 
     * @param userId The user ID to set
     */
    public void setUserId(Long userId) {
        this.userId = userId;
    }

    /**
     * Get the rating value (1-5)
     * 
     * @return The rating value
     */
    public Integer getRating() {
        return rating;
    }

    /**
     * Set the rating value
     * 
     * @param rating The rating value to set (should be between 1 and 5)
     */
    public void setRating(Integer rating) {
        // FIXME: Add validation to ensure rating is between 1 and 5
        this.rating = rating;
    }

    /**
     * Get the review text content
     * 
     * @return The review text
     */
    public String getReviewText() {
        return reviewText;
    }

    /**
     * Set the review text content
     * 
     * @param reviewText The review text to set
     */
    public void setReviewText(String reviewText) {
        this.reviewText = reviewText;
    }

    /**
     * Check if this is a verified purchase review
     * 
     * @return True if this is a verified purchase, false otherwise
     */
    public Boolean getIsVerifiedPurchase() {
        return isVerifiedPurchase;
    }

    /**
     * Set whether this is a verified purchase review
     * 
     * @param isVerifiedPurchase True if verified purchase, false otherwise
     */
    public void setIsVerifiedPurchase(Boolean isVerifiedPurchase) {
        this.isVerifiedPurchase = isVerifiedPurchase;
    }

    /**
     * Check if this review is approved
     * 
     * @return True if approved, false if pending or rejected
     */
    public Boolean getIsApproved() {
        return isApproved;
    }

    /**
     * Set the approval status of this review
     * 
     * @param isApproved True to mark as approved, false otherwise
     */
    public void setIsApproved(Boolean isApproved) {
        this.isApproved = isApproved;
    }

    /**
     * Get the date and time when this review was submitted
     * 
     * @return The review submission date and time
     */
    public LocalDateTime getReviewDate() {
        return reviewDate;
    }

    /**
     * Set the date and time when this review was submitted
     * 
     * @param reviewDate The review submission date and time
     */
    public void setReviewDate(LocalDateTime reviewDate) {
        this.reviewDate = reviewDate;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ProductReviewDto that = (ProductReviewDto) o;
        return Objects.equals(id, that.id) &&
               Objects.equals(productId, that.productId) &&
               Objects.equals(userId, that.userId) &&
               Objects.equals(rating, that.rating);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, productId, userId, rating);
    }

    @Override
    public String toString() {
        return "ProductReviewDto{" +
               "id=" + id +
               ", productId=" + productId +
               ", userId=" + userId +
               ", rating=" + rating +
               ", reviewText='" + (reviewText != null ? reviewText.substring(0, Math.min(reviewText.length(), 20)) + "..." : null) + '\'' +
               ", isVerifiedPurchase=" + isVerifiedPurchase +
               ", isApproved=" + isApproved +
               ", reviewDate=" + reviewDate +
               '}';
    }

    /**
     * Builder pattern for constructing ProductReviewDto objects
     */
    public static class Builder {
        private Long id;
        private Long productId;
        private Long userId;
        private Integer rating;
        private String reviewText;
        private Boolean isVerifiedPurchase;
        private Boolean isApproved;
        private LocalDateTime reviewDate;

        public Builder id(Long id) {
            this.id = id;
            return this;
        }

        public Builder productId(Long productId) {
            this.productId = productId;
            return this;
        }

        public Builder userId(Long userId) {
            this.userId = userId;
            return this;
        }

        public Builder rating(Integer rating) {
            this.rating = rating;
            return this;
        }

        public Builder reviewText(String reviewText) {
            this.reviewText = reviewText;
            return this;
        }

        public Builder isVerifiedPurchase(Boolean isVerifiedPurchase) {
            this.isVerifiedPurchase = isVerifiedPurchase;
            return this;
        }

        public Builder isApproved(Boolean isApproved) {
            this.isApproved = isApproved;
            return this;
        }

        public Builder reviewDate(LocalDateTime reviewDate) {
            this.reviewDate = reviewDate;
            return this;
        }

        public ProductReviewDto build() {
            ProductReviewDto dto = new ProductReviewDto();
            dto.id = this.id;
            dto.productId = this.productId;
            dto.userId = this.userId;
            dto.rating = this.rating;
            dto.reviewText = this.reviewText;
            dto.isVerifiedPurchase = this.isVerifiedPurchase;
            dto.isApproved = this.isApproved;
            dto.reviewDate = this.reviewDate;
            return dto;
        }
    }

    /**
     * Create a new builder instance
     * 
     * @return A new builder for ProductReviewDto
     */
    public static Builder builder() {
        return new Builder();
    }
}