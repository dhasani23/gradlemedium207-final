package com.gradlemedium207.productcatalog.repository;

import com.gradlemedium207.productcatalog.model.ProductVariant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * JPA repository for product variant data access operations.
 * 
 * This repository provides standard CRUD operations for ProductVariant entities
 * as well as custom query methods for specific business requirements.
 * 
 * It extends JpaRepository which provides standard methods like findAll(), findById(),
 * save(), delete(), etc.
 */
@Repository
public interface ProductVariantRepository extends JpaRepository<ProductVariant, Long> {
    
    /**
     * Find all variants belonging to a specific product identified by its ID.
     * 
     * @param productId The ID of the product whose variants to retrieve
     * @return List of product variants
     */
    List<ProductVariant> findByProductId(Long productId);
    
    /**
     * Find a specific variant by its unique SKU (Stock Keeping Unit).
     * 
     * @param sku The SKU to search for
     * @return The product variant or null if not found
     */
    ProductVariant findBySku(String sku);
    
    /**
     * Find all variants that have stock quantity greater than the specified amount.
     * 
     * @param quantity The minimum quantity threshold
     * @return List of product variants with stock greater than the specified quantity
     */
    List<ProductVariant> findByStockQuantityGreaterThan(Integer quantity);
    
    /**
     * Find a specific variant by product ID and variant name.
     * 
     * @param productId The ID of the product
     * @param variantName The name of the variant
     * @return The product variant or null if not found
     */
    ProductVariant findByProductIdAndVariantName(Long productId, String variantName);
    
    /**
     * Count how many variants are available for a specific product.
     * 
     * @param productId The product ID to count variants for
     * @return Count of variants for the product
     */
    long countByProductId(Long productId);
    
    /**
     * Find all variants that are currently in stock (stock quantity > 0).
     * 
     * @return List of in-stock product variants
     */
    @Query("SELECT v FROM ProductVariant v WHERE v.stockQuantity > 0")
    List<ProductVariant> findInStockVariants();
    
    /**
     * Find all variants for a product that are currently in stock.
     * 
     * @param productId The ID of the product
     * @return List of in-stock product variants for the specified product
     */
    @Query("SELECT v FROM ProductVariant v WHERE v.product.id = :productId AND v.stockQuantity > 0")
    List<ProductVariant> findInStockVariantsByProductId(@Param("productId") Long productId);
    
    /**
     * Delete all variants associated with a specific product.
     * 
     * @param productId The ID of the product
     */
    void deleteByProductId(Long productId);
    
    // TODO: Add method to find variants by price range
    
    // TODO: Add method to find variants by specific attribute value
}