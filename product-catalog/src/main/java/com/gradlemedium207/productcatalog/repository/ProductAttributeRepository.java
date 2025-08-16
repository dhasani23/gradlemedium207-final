package com.gradlemedium207.productcatalog.repository;

import com.gradlemedium207.productcatalog.model.ProductAttribute;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * JPA repository for product attribute data access operations.
 * 
 * This interface provides standard CRUD operations by extending JpaRepository and
 * defines custom query methods to support various product attribute search and filtering scenarios.
 * It enables efficient retrieval of product attributes based on different criteria such as
 * product ID, attribute name, and attribute type.
 */
@Repository
public interface ProductAttributeRepository extends JpaRepository<ProductAttribute, Long> {
    
    /**
     * Find attributes by product ID.
     * 
     * @param productId The product ID to search for
     * @return List of product attributes associated with the specified product
     */
    List<ProductAttribute> findByProductId(Long productId);
    
    /**
     * Find attributes by attribute name.
     * 
     * @param attributeName The attribute name to search for
     * @return List of product attributes with the matching name across all products
     */
    List<ProductAttribute> findByAttributeName(String attributeName);
    
    /**
     * Find attribute by product ID and attribute name.
     * This combination should be unique, so the method returns a single ProductAttribute.
     * 
     * @param productId The product ID to filter by
     * @param attributeName The attribute name to filter by
     * @return The product attribute matching both criteria or null if not found
     */
    ProductAttribute findByProductIdAndAttributeName(Long productId, String attributeName);
    
    /**
     * Find attributes by attribute type.
     * 
     * @param attributeType The attribute type to search for (e.g., STRING, NUMBER, BOOLEAN)
     * @return List of product attributes of the specified type
     */
    List<ProductAttribute> findByAttributeType(String attributeType);
    
    /**
     * Find attributes by product ID and attribute type.
     * 
     * @param productId The product ID to filter by
     * @param attributeType The attribute type to filter by
     * @return List of product attributes matching both criteria
     */
    List<ProductAttribute> findByProductIdAndAttributeType(Long productId, String attributeType);
    
    /**
     * Find attributes by attribute name containing the specified text (case-insensitive).
     * 
     * @param text The text to search for within attribute names
     * @return List of product attributes with names containing the specified text
     */
    List<ProductAttribute> findByAttributeNameContainingIgnoreCase(String text);
    
    /**
     * Find attributes by attribute value containing the specified text (case-insensitive).
     * 
     * @param text The text to search for within attribute values
     * @return List of product attributes with values containing the specified text
     */
    List<ProductAttribute> findByAttributeValueContainingIgnoreCase(String text);
    
    /**
     * Count attributes by product ID.
     * 
     * @param productId The product ID to count attributes for
     * @return The number of attributes associated with the specified product
     */
    long countByProductId(Long productId);
    
    /**
     * Delete all attributes associated with a product.
     * 
     * @param productId The product ID whose attributes should be deleted
     */
    void deleteByProductId(Long productId);
    
    // TODO: Add method for batch attribute operations
    
    // FIXME: Consider adding caching for frequently accessed attributes
}