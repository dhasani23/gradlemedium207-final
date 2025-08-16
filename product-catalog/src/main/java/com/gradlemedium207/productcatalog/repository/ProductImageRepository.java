package com.gradlemedium207.productcatalog.repository;

import com.gradlemedium207.productcatalog.model.ProductImage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * JPA repository for product image data access operations.
 * 
 * This repository provides functionality for CRUD operations on ProductImage entities
 * and additional query methods for finding images by product ID, primary status, 
 * and sort order.
 */
@Repository
public interface ProductImageRepository extends JpaRepository<ProductImage, Long> {
    
    /**
     * Find all images associated with a specific product.
     *
     * @param productId The ID of the product
     * @return List of product images for the specified product
     */
    List<ProductImage> findByProductId(Long productId);
    
    /**
     * Find the primary image for a specific product.
     * 
     * @param productId The ID of the product
     * @return The primary product image or null if none exists
     */
    ProductImage findByProductIdAndIsPrimaryTrue(Long productId);
    
    /**
     * Find all images for a specific product ordered by their sort order.
     * 
     * @param productId The ID of the product
     * @return List of product images ordered by sort order (ascending)
     */
    List<ProductImage> findByProductIdOrderBySortOrder(Long productId);
    
    /**
     * Count the number of images for a specific product.
     * 
     * @param productId The ID of the product
     * @return The number of images associated with the product
     */
    long countByProductId(Long productId);
    
    /**
     * Check if a product has a primary image.
     * 
     * @param productId The ID of the product
     * @return True if the product has a primary image, false otherwise
     */
    boolean existsByProductIdAndIsPrimaryTrue(Long productId);
    
    /**
     * Find images for a specific product with a sort order greater than the specified value.
     * Useful for reordering images.
     * 
     * @param productId The ID of the product
     * @param sortOrder The minimum sort order value
     * @return List of product images with sort order greater than specified value
     */
    @Query("SELECT pi FROM ProductImage pi WHERE pi.product.id = :productId AND pi.sortOrder > :sortOrder ORDER BY pi.sortOrder")
    List<ProductImage> findByProductIdAndSortOrderGreaterThanOrderBySortOrder(
            @Param("productId") Long productId,
            @Param("sortOrder") Integer sortOrder);
    
    /**
     * Delete all images associated with a specific product.
     * 
     * @param productId The ID of the product
     * @return The number of images deleted
     */
    long deleteByProductId(Long productId);
}