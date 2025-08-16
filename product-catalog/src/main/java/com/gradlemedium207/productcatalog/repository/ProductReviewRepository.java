package com.gradlemedium207.productcatalog.repository;

import com.gradlemedium207.productcatalog.model.ProductReview;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * JPA repository for product review data access operations.
 * 
 * This repository provides methods to perform CRUD operations and custom queries
 * for ProductReview entities. It extends JpaRepository to inherit common data access
 * methods while adding custom methods for specific business requirements related
 * to product reviews.
 */
@Repository
public interface ProductReviewRepository extends JpaRepository<ProductReview, Long> {

    /**
     * Find all reviews for a specific product
     *
     * @param productId The ID of the product
     * @return List of ProductReview entities for the given product
     */
    List<ProductReview> findByProductId(Long productId);

    /**
     * Find all reviews created by a specific user
     *
     * @param userId The ID of the user
     * @return List of ProductReview entities created by the given user
     */
    List<ProductReview> findByUserId(Long userId);

    /**
     * Find all approved reviews for a specific product
     *
     * @param productId The ID of the product
     * @return List of approved ProductReview entities for the given product
     */
    List<ProductReview> findByProductIdAndIsApprovedTrue(Long productId);

    /**
     * Find reviews with a rating greater than or equal to the specified value
     *
     * @param rating The minimum rating value
     * @return List of ProductReview entities with ratings higher than or equal to the given value
     */
    List<ProductReview> findByRatingGreaterThanEqual(Integer rating);

    /**
     * Count the number of reviews for a specific product
     *
     * @param productId The ID of the product
     * @return The count of reviews for the given product
     */
    Long countByProductId(Long productId);

    /**
     * Calculate the average rating for a specific product
     *
     * @param productId The ID of the product
     * @return The average rating for the given product, or null if no reviews exist
     */
    @Query("SELECT AVG(pr.rating) FROM ProductReview pr WHERE pr.product.id = :productId")
    Double findAverageRatingByProductId(@Param("productId") Long productId);
    
    /**
     * Find approved and verified purchase reviews for a specific product
     * 
     * TODO: Consider adding pagination support for large result sets
     *
     * @param productId The ID of the product
     * @return List of approved and verified purchase reviews
     */
    @Query("SELECT pr FROM ProductReview pr WHERE pr.product.id = :productId " +
           "AND pr.isApproved = true AND pr.isVerifiedPurchase = true")
    List<ProductReview> findVerifiedAndApprovedReviewsByProductId(@Param("productId") Long productId);
    
    /**
     * Find the most recent reviews for a specific product
     *
     * @param productId The ID of the product
     * @param limit Maximum number of reviews to return
     * @return List of the most recent reviews for the given product
     */
    @Query(value = "SELECT * FROM product_reviews WHERE product_id = :productId " +
                  "ORDER BY review_date DESC LIMIT :limit", 
           nativeQuery = true)
    List<ProductReview> findMostRecentReviewsByProductId(
            @Param("productId") Long productId,
            @Param("limit") int limit);
            
    /**
     * FIXME: The findAverageRatingByProductId method currently includes all reviews, 
     * even non-approved ones. Consider adding an overloaded method that only includes approved reviews.
     */
     
    /**
     * Find a product review by its ID
     * 
     * @param reviewId The ID of the review
     * @return The product review with the specified ID or null if not found
     */
    ProductReview findById(Long reviewId);
    
    /**
     * Check if a product review with the given ID exists
     * 
     * @param reviewId The ID of the review to check
     * @return true if a review with the given ID exists, false otherwise
     */
    boolean existsById(Long reviewId);
    
    /**
     * Delete a product review by its ID
     * 
     * @param reviewId The ID of the review to delete
     */
    void deleteById(Long reviewId);
    
    /**
     * Find reviews for a specific product that are approved, ordered by review date
     * 
     * @param productId The ID of the product
     * @param isApproved The approval status to filter by
     * @return List of product reviews matching the criteria
     */
    List<ProductReview> findByProductIdAndIsApprovedOrderByReviewDateDesc(Long productId, boolean isApproved);
    
    /**
     * Find reviews created by a specific user, ordered by review date
     * 
     * @param userId The ID of the user
     * @return List of product reviews created by the user
     */
    List<ProductReview> findByUserIdOrderByReviewDateDesc(Long userId);
    
    /**
     * Count the number of reviews for a specific product with a specific approval status
     * 
     * @param productId The ID of the product
     * @param isApproved The approval status to filter by
     * @return The count of reviews matching the criteria
     */
    Long countByProductIdAndIsApproved(Long productId, boolean isApproved);
    
    /**
     * Calculate the average rating for a specific product with a specific approval status
     * 
     * @param productId The ID of the product
     * @param isApproved The approval status to filter by
     * @return The average rating for reviews matching the criteria
     */
    @Query("SELECT AVG(pr.rating) FROM ProductReview pr WHERE pr.product.id = :productId AND pr.isApproved = :isApproved")
    Double calculateAverageRatingForProductAndApproval(
            @Param("productId") Long productId, 
            @Param("isApproved") boolean isApproved);
            
    /**
     * Calculate the average rating for a specific product
     * 
     * @param productId The ID of the product
     * @return The average rating for the product
     */
    @Query("SELECT AVG(pr.rating) FROM ProductReview pr WHERE pr.product.id = :productId AND pr.isApproved = true")
    Double calculateAverageRatingForProduct(@Param("productId") Long productId);
}