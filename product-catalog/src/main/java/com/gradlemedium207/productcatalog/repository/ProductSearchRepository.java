package com.gradlemedium207.productcatalog.repository;

import com.gradlemedium207.productcatalog.search.ProductSearchDocument;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

/**
 * Elasticsearch repository for product search operations.
 * This repository provides methods for searching products using Elasticsearch.
 * 
 * <p>The repository extends ElasticsearchRepository which provides basic CRUD operations
 * and search functionality for the ProductSearchDocument entity in the Elasticsearch index.
 * </p>
 */
@Repository
public interface ProductSearchRepository extends ElasticsearchRepository<ProductSearchDocument, String> {
    
    /**
     * Find products by exact name match.
     * 
     * @param name the product name to search for
     * @return list of products with the exact name
     */
    List<ProductSearchDocument> findByName(String name);
    
    /**
     * Find products with names containing the specified text.
     * This is a partial text search on the product name field.
     * 
     * @param name the text to search within product names
     * @return list of products with names containing the text
     */
    List<ProductSearchDocument> findByNameContaining(String name);
    
    /**
     * Find products by category name.
     * 
     * @param categoryName the category name to search for
     * @return list of products belonging to the specified category
     */
    List<ProductSearchDocument> findByCategoryName(String categoryName);
    
    /**
     * Find products by brand name.
     * 
     * @param brand the brand name to search for
     * @return list of products from the specified brand
     */
    List<ProductSearchDocument> findByBrand(String brand);
    
    /**
     * Find products within a specified price range.
     * 
     * @param minPrice the minimum price (inclusive)
     * @param maxPrice the maximum price (inclusive)
     * @return list of products within the specified price range
     */
    List<ProductSearchDocument> findByPriceBetween(BigDecimal minPrice, BigDecimal maxPrice);
    
    /**
     * Find products by brand and category.
     * This method demonstrates combining multiple search criteria.
     * 
     * @param brand the brand name
     * @param categoryName the category name
     * @return list of products matching both criteria
     */
    List<ProductSearchDocument> findByBrandAndCategoryName(String brand, String categoryName);
    
    /**
     * Find top rated products (with rating above threshold) in a category.
     * 
     * @param categoryName the category name
     * @param ratingThreshold the minimum rating threshold
     * @return list of products matching the criteria
     */
    List<ProductSearchDocument> findByCategoryNameAndAverageRatingGreaterThan(String categoryName, Double ratingThreshold);
    
    /**
     * Find products by a specific tag.
     * 
     * @param tag the tag to search for
     * @return list of products with the specified tag
     */
    List<ProductSearchDocument> findByTagsContaining(String tag);
    
    // TODO: Add more complex search methods that use @Query annotation for custom Elasticsearch queries
    
    /**
     * Find products that have been reviewed at least a certain number of times.
     * 
     * @param minReviews the minimum number of reviews
     * @return list of products with at least the specified number of reviews
     */
    List<ProductSearchDocument> findByReviewCountGreaterThanEqual(Integer minReviews);
    
    // FIXME: Consider adding methods for faceted search and aggregations for product analytics
}