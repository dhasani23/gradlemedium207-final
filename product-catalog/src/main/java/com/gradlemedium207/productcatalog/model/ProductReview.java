package com.gradlemedium207.productcatalog.model;

import com.gradlemedium207.common.entity.BaseEntity;

import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * Entity representing customer reviews and ratings for products.
 * 
 * This entity extends BaseEntity to inherit common fields like id, createdDate, updatedDate,
 * version, createdBy, and updatedBy. It stores review information including ratings,
 * review text, and verification status.
 */
@Entity
@Table(name = "product_reviews")
public class ProductReview extends BaseEntity {

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "rating", nullable = false)
    private Integer rating;

    @Column(name = "review_text", length = 2000)
    private String reviewText;

    @Column(name = "is_verified_purchase")
    private Boolean isVerifiedPurchase = false;

    @Column(name = "is_approved")
    private Boolean isApproved = false;

    @Column(name = "review_date", nullable = false)
    private LocalDateTime reviewDate;

    /**
     * Default constructor required by JPA
     */
    public ProductReview() {
        // Initialize with current date/time
        this.reviewDate = LocalDateTime.now();
    }

    /**
     * Constructor with essential review fields
     *
     * @param product The product being reviewed
     * @param userId The ID of the user writing the review
     * @param rating The rating (1-5)
     */
    public ProductReview(Product product, Long userId, Integer rating) {
        this();
        this.product = product;
        this.userId = userId;
        setRating(rating); // Use the setter to validate the rating
    }

    /**
     * Get review ID
     *
     * @return The review ID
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
     * @param product The product to associate with this review
     */
    public void setProduct(Product product) {
        this.product = product;
    }

    /**
     * Get user ID
     *
     * @return The user ID
     */
    public Long getUserId() {
        return userId;
    }

    /**
     * Set user ID
     *
     * @param userId The user ID
     */
    public void setUserId(Long userId) {
        this.userId = userId;
    }

    /**
     * Get rating
     *
     * @return The rating value (1-5)
     */
    public Integer getRating() {
        return rating;
    }

    /**
     * Set rating with validation
     *
     * @param rating The rating value (must be between 1 and 5)
     * @throws IllegalArgumentException if rating is outside the valid range
     */
    public void setRating(Integer rating) {
        // Validate rating is between 1 and 5
        if (rating != null && (rating < 1 || rating > 5)) {
            throw new IllegalArgumentException("Rating must be between 1 and 5");
        }
        this.rating = rating;
    }

    /**
     * Get review text
     *
     * @return The review text content
     */
    public String getReviewText() {
        return reviewText;
    }

    /**
     * Set review text
     *
     * @param reviewText The review text content
     */
    public void setReviewText(String reviewText) {
        this.reviewText = reviewText;
    }

    /**
     * Check if the review is from a verified purchase
     *
     * @return True if this is a verified purchase review, false otherwise
     */
    public Boolean getIsVerifiedPurchase() {
        return isVerifiedPurchase;
    }

    /**
     * Set whether the review is from a verified purchase
     *
     * @param isVerifiedPurchase True if this is a verified purchase review
     */
    public void setIsVerifiedPurchase(Boolean isVerifiedPurchase) {
        this.isVerifiedPurchase = isVerifiedPurchase;
    }

    /**
     * Check if the review is approved
     *
     * @return True if the review is approved, false otherwise
     */
    public Boolean getIsApproved() {
        return isApproved;
    }

    /**
     * Set whether the review is approved
     *
     * @param isApproved True if the review is approved
     */
    public void setIsApproved(Boolean isApproved) {
        this.isApproved = isApproved;
    }

    /**
     * Get review date and time
     *
     * @return The review date and time
     */
    public LocalDateTime getReviewDate() {
        return reviewDate;
    }

    /**
     * Set review date and time
     *
     * @param reviewDate The review date and time
     */
    public void setReviewDate(LocalDateTime reviewDate) {
        this.reviewDate = reviewDate;
    }

    /**
     * Calculate the helpfulness score of this review
     * 
     * TODO: Implement a more sophisticated algorithm based on user feedback
     * 
     * @return A score representing review helpfulness
     */
    public double calculateHelpfulnessScore() {
        // FIXME: This is a placeholder implementation
        // Should consider factors like:
        // - Number of users who found it helpful
        // - Review length/quality
        // - User reputation
        double score = 0.0;
        
        // Basic factors
        if (isVerifiedPurchase != null && isVerifiedPurchase) {
            score += 1.0; // Verified purchases are more trustworthy
        }
        
        if (reviewText != null && reviewText.length() > 100) {
            score += 0.5; // Longer reviews tend to be more helpful
        }
        
        return score;
    }

    @Override
    public String toString() {
        return "ProductReview{" +
                "id=" + getId() +
                ", product=" + (product != null ? product.getName() : "null") +
                ", userId=" + userId +
                ", rating=" + rating +
                ", isVerifiedPurchase=" + isVerifiedPurchase +
                ", isApproved=" + isApproved +
                ", reviewDate=" + reviewDate +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        
        ProductReview that = (ProductReview) o;
        
        // Use ID for equality if available
        if (getId() != null && that.getId() != null) {
            return getId().equals(that.getId());
        }
        
        // Otherwise use composite identity
        return userId != null && userId.equals(that.userId) &&
               product != null && product.equals(that.product) &&
               reviewDate != null && reviewDate.equals(that.reviewDate);
    }

    @Override
    public int hashCode() {
        int result = getId() != null ? getId().hashCode() : 0;
        result = 31 * result + (userId != null ? userId.hashCode() : 0);
        result = 31 * result + (product != null ? product.getId() != null ? product.getId().hashCode() : 0 : 0);
        result = 31 * result + (reviewDate != null ? reviewDate.hashCode() : 0);
        return result;
    }
}