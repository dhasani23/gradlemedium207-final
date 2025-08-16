package com.gradlemedium207.productcatalog.repository;

import com.gradlemedium207.productcatalog.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * JPA repository for category data access operations.
 * 
 * This repository provides methods for interacting with Category entities
 * in the database, including custom query methods for finding categories
 * by various criteria.
 */
@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
    
    /**
     * Find a category by its name
     * 
     * @param name The name of the category to find
     * @return The matching Category entity or null if not found
     */
    Category findByName(String name);
    
    /**
     * Find categories by parent category ID
     * 
     * @param parentId The ID of the parent category
     * @return List of categories that have the specified parent ID
     */
    List<Category> findByParentCategoryId(Long parentId);
    
    /**
     * Find root categories (categories that don't have a parent category)
     * 
     * @return List of root categories
     */
    List<Category> findByParentCategoryIsNull();
    
    /**
     * Find active categories
     * 
     * @return List of active categories
     */
    List<Category> findByIsActiveTrue();
    
    /**
     * Find active categories ordered by sort order
     * 
     * @return List of active categories ordered by sort order (ascending)
     */
    List<Category> findByIsActiveTrueOrderBySortOrder();
}