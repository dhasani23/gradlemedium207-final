package com.gradlemedium207.productcatalog.repository;

import com.gradlemedium207.productcatalog.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

/**
 * JPA repository for product data access operations.
 * 
 * This interface provides standard CRUD operations by extending JpaRepository and
 * defines custom query methods to support various product search and filtering scenarios.
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    
    /**
     * Find products by name.
     * 
     * @param name The product name to search for
     * @return List of products matching the given name
     */
    List<Product> findByName(String name);
    
    /**
     * Find product by SKU (Stock Keeping Unit).
     * SKU is expected to be unique, so this method returns a single Product.
     * 
     * @param sku The SKU to search for
     * @return The product with the matching SKU or null if not found
     */
    Product findBySku(String sku);
    
    /**
     * Find products by category ID.
     * 
     * @param categoryId The category ID to filter by
     * @return List of products belonging to the specified category
     */
    List<Product> findByCategoryId(Long categoryId);
    
    /**
     * Find products by brand.
     * 
     * @param brand The brand name to filter by
     * @return List of products of the specified brand
     */
    List<Product> findByBrand(String brand);
    
    /**
     * Find products within a price range.
     * 
     * @param minPrice The minimum price (inclusive)
     * @param maxPrice The maximum price (inclusive)
     * @return List of products within the specified price range
     */
    List<Product> findByPriceBetween(BigDecimal minPrice, BigDecimal maxPrice);
    
    /**
     * Find active products.
     * 
     * @return List of products with isActive flag set to true
     */
    List<Product> findByIsActiveTrue();
    
    /**
     * Find products with name containing the specified text (case-insensitive).
     * 
     * @param name The text to search for within product names
     * @return List of products with names containing the specified text
     */
    List<Product> findByNameContainingIgnoreCase(String name);
    
    /**
     * Find products by category ID and active status.
     * 
     * @param categoryId The category ID to filter by
     * @param isActive The active status to filter by
     * @return List of products matching the criteria
     */
    List<Product> findByCategoryIdAndIsActive(Long categoryId, Boolean isActive);
    
    /**
     * Find products by brand and price range.
     * 
     * @param brand The brand to filter by
     * @param minPrice The minimum price (inclusive)
     * @param maxPrice The maximum price (inclusive)
     * @return List of products matching the criteria
     */
    List<Product> findByBrandAndPriceBetween(String brand, BigDecimal minPrice, BigDecimal maxPrice);
    
    /**
     * Find active products by brand.
     * 
     * @param brand The brand to filter by
     * @return List of active products of the specified brand
     */
    List<Product> findByBrandAndIsActiveTrue(String brand);
    
    /**
     * Find active products with name containing the specified text (case-insensitive).
     * 
     * @param name The text to search for within product names
     * @return List of active products with names containing the specified text
     */
    List<Product> findByNameContainingIgnoreCaseAndIsActiveTrue(String name);
    
    /**
     * Count products by category ID.
     * 
     * @param categoryId The category ID to count products for
     * @return The number of products in the specified category
     */
    long countByCategoryId(Long categoryId);
    
    /**
     * Count active products by brand.
     * 
     * @param brand The brand to count products for
     * @return The number of active products of the specified brand
     */
    long countByBrandAndIsActiveTrue(String brand);
    
    // TODO: Add method for advanced product search with multiple criteria
    
    // FIXME: The query method findByCategoryId needs optimization for large datasets
}