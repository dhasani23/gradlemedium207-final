package com.gradlemedium207.productcatalog.service;

import com.gradlemedium207.productcatalog.dto.ProductReviewDto;
import com.gradlemedium207.productcatalog.mapper.ProductReviewMapper;
import com.gradlemedium207.productcatalog.model.Product;
import com.gradlemedium207.productcatalog.model.ProductReview;
import com.gradlemedium207.productcatalog.repository.ProductReviewRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityNotFoundException;
import java.util.List;
import java.util.Optional;

/**
 * Service for managing product reviews and ratings.
 * 
 * This service handles operations related to product reviews including
 * creating, updating, retrieving, and analyzing review data.
 */
@Service
public class ProductReviewService {

    private static final Logger logger = LoggerFactory.getLogger(ProductReviewService.class);
    
    private final ProductReviewRepository productReviewRepository;
    private final ProductReviewMapper productReviewMapper;

    /**
     * Constructor with required dependencies
     * 
     * @param productReviewRepository Repository for accessing product review data
     * @param productReviewMapper Mapper for converting between entities and DTOs
     */
    @Autowired
    public ProductReviewService(ProductReviewRepository productReviewRepository, 
                               ProductReviewMapper productReviewMapper) {
        this.productReviewRepository = productReviewRepository;
        this.productReviewMapper = productReviewMapper;
    }

    /**
     * Get all reviews for a specific product
     *
     * @param productId The ID of the product
     * @return List of product review DTOs
     */
    @Transactional(readOnly = true)
    public List<ProductReviewDto> getReviewsByProductId(Long productId) {
        logger.debug("Retrieving reviews for product ID: {}", productId);
        
        List<ProductReview> reviews = productReviewRepository.findByProductIdAndIsApprovedOrderByReviewDateDesc(productId, true);
        return productReviewMapper.toDtoList(reviews);
    }

    /**
     * Create a new product review
     *
     * @param reviewDto The review data to create
     * @return The created review DTO with generated ID
     * @throws EntityNotFoundException if product is not found
     */
    @Transactional
    public ProductReviewDto createReview(ProductReviewDto reviewDto) {
        logger.debug("Creating review for product ID: {}", reviewDto.getProductId());
        
        // TODO: Implement product lookup from ProductService
        // For now, we create a dummy product with the ID
        if (reviewDto.getProductId() == null) {
            throw new IllegalArgumentException("Product ID cannot be null");
        }
        
        // FIXME: This is a temporary solution until we integrate with ProductService
        Product product = new Product();
        product.setId(reviewDto.getProductId());
        
        // Set default values if not provided
        if (reviewDto.getIsApproved() == null) {
            reviewDto.setIsApproved(false); // New reviews are not approved by default
        }
        
        if (reviewDto.getIsVerifiedPurchase() == null) {
            reviewDto.setIsVerifiedPurchase(false);
        }
        
        // Convert DTO to entity
        ProductReview review = productReviewMapper.toEntity(reviewDto, product);
        
        // Validate the review
        validateReview(review);
        
        // Save the review
        review = productReviewRepository.save(review);
        
        // Convert back to DTO and return
        return productReviewMapper.toDto(review);
    }

    /**
     * Update an existing product review
     *
     * @param reviewId The ID of the review to update
     * @param reviewDto The updated review data
     * @return The updated review DTO
     * @throws EntityNotFoundException if review is not found
     */
    @Transactional
    public ProductReviewDto updateReview(Long reviewId, ProductReviewDto reviewDto) {
        logger.debug("Updating review with ID: {}", reviewId);
        
        // Find the existing review
        ProductReview existingReview = productReviewRepository.findById(reviewId);
        if (existingReview == null) {
            throw new EntityNotFoundException("Review not found with ID: " + reviewId);
        }
        
        // Update the entity with data from the DTO
        productReviewMapper.updateEntityFromDto(existingReview, reviewDto);
        
        // Validate the updated review
        validateReview(existingReview);
        
        // Save the updated review
        existingReview = productReviewRepository.save(existingReview);
        
        // Convert to DTO and return
        return productReviewMapper.toDto(existingReview);
    }

    /**
     * Delete a product review
     *
     * @param reviewId The ID of the review to delete
     * @throws EntityNotFoundException if review is not found
     */
    @Transactional
    public void deleteReview(Long reviewId) {
        logger.debug("Deleting review with ID: {}", reviewId);
        
        // Check if review exists
        if (!productReviewRepository.existsById(reviewId)) {
            throw new EntityNotFoundException("Review not found with ID: " + reviewId);
        }
        
        // Delete the review
        productReviewRepository.deleteById(reviewId);
    }

    /**
     * Approve a product review
     *
     * @param reviewId The ID of the review to approve
     * @throws EntityNotFoundException if review is not found
     */
    @Transactional
    public void approveReview(Long reviewId) {
        logger.debug("Approving review with ID: {}", reviewId);
        
        // Find the existing review
        ProductReview review = productReviewRepository.findById(reviewId);
        if (review == null) {
            throw new EntityNotFoundException("Review not found with ID: " + reviewId);
        }
        
        // Set approved flag
        review.setIsApproved(true);
        
        // Save the updated review
        productReviewRepository.save(review);
    }

    /**
     * Get the average rating for a product
     *
     * @param productId The ID of the product
     * @return The average rating or 0.0 if no reviews exist
     */
    @Transactional(readOnly = true)
    public Double getAverageRating(Long productId) {
        logger.debug("Getting average rating for product ID: {}", productId);
        
        // Get average rating from repository, consider only approved reviews
        Double avgRating = productReviewRepository.calculateAverageRatingForProductAndApproval(productId, true);
        
        // If no reviews exist, return 0.0
        return avgRating != null ? avgRating : 0.0;
    }

    /**
     * Get the number of reviews for a product
     *
     * @param productId The ID of the product
     * @return The number of reviews
     */
    @Transactional(readOnly = true)
    public Integer getReviewCount(Long productId) {
        logger.debug("Getting review count for product ID: {}", productId);
        
        // Count approved reviews only
        Long count = productReviewRepository.countByProductIdAndIsApproved(productId, true);
        return count != null ? count.intValue() : 0;
    }
    
    /**
     * Validate a product review
     *
     * @param review The review to validate
     * @throws IllegalArgumentException if validation fails
     */
    private void validateReview(ProductReview review) {
        // Validate product
        if (review.getProduct() == null || review.getProduct().getId() == null) {
            throw new IllegalArgumentException("Product must be specified");
        }
        
        // Validate user
        if (review.getUserId() == null) {
            throw new IllegalArgumentException("User ID must be specified");
        }
        
        // Validate rating
        if (review.getRating() == null) {
            throw new IllegalArgumentException("Rating must be specified");
        }
        
        if (review.getRating() < 1 || review.getRating() > 5) {
            throw new IllegalArgumentException("Rating must be between 1 and 5");
        }
        
        // Validate review text length if provided
        if (review.getReviewText() != null && review.getReviewText().length() > 2000) {
            throw new IllegalArgumentException("Review text cannot exceed 2000 characters");
        }
        
        // TODO: Implement additional business validation rules
        // For example:
        // - Check if user has purchased the product
        // - Check for profanity in review text
        // - Check for duplicate reviews from the same user
    }
}