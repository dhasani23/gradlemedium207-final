package com.gradlemedium207.productcatalog.controller;

import com.gradlemedium207.productcatalog.service.CategoryService;
import com.gradlemedium207.productcatalog.dto.CategoryDto;
import com.gradlemedium207.common.dto.ResponseDto;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.logging.Logger;

/**
 * REST controller for category management operations.
 * Provides endpoints for CRUD operations on product categories
 * and retrieving category hierarchies.
 */
@RestController
@RequestMapping("/api/v1/categories")
public class CategoryController {

    private static final Logger logger = Logger.getLogger(CategoryController.class.getName());

    private final CategoryService categoryService;

    /**
     * Constructor for dependency injection
     * 
     * @param categoryService Service for category operations
     */
    @Autowired
    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    /**
     * Retrieves all categories
     *
     * @return ResponseEntity containing list of all categories
     */
    @GetMapping
    public ResponseEntity<List<CategoryDto>> getAllCategories() {
        logger.info("Retrieving all categories");
        List<CategoryDto> categories = categoryService.getAllCategories();
        return new ResponseEntity<>(categories, HttpStatus.OK);
    }

    /**
     * Retrieves a specific category by ID
     *
     * @param id Category ID
     * @return ResponseEntity containing the requested category
     */
    @GetMapping("/{id}")
    public ResponseEntity<CategoryDto> getCategoryById(@PathVariable Long id) {
        logger.info("Retrieving category with ID: " + id);
        CategoryDto category = categoryService.getCategoryById(id);
        
        if (category == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        
        return new ResponseEntity<>(category, HttpStatus.OK);
    }

    /**
     * Creates a new category
     *
     * @param categoryDto Category data
     * @return ResponseEntity containing the created category
     */
    @PostMapping
    public ResponseEntity<CategoryDto> createCategory(@RequestBody CategoryDto categoryDto) {
        logger.info("Creating new category: " + categoryDto.getName());
        
        // Validate category data
        if (categoryDto.getName() == null || categoryDto.getName().trim().isEmpty()) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
        
        CategoryDto createdCategory = categoryService.createCategory(categoryDto);
        return new ResponseEntity<>(createdCategory, HttpStatus.CREATED);
    }

    /**
     * Updates an existing category
     *
     * @param id Category ID
     * @param categoryDto Updated category data
     * @return ResponseEntity containing the updated category
     */
    @PutMapping("/{id}")
    public ResponseEntity<CategoryDto> updateCategory(@PathVariable Long id, 
                                                     @RequestBody CategoryDto categoryDto) {
        logger.info("Updating category with ID: " + id);
        
        // Ensure the ID in the path matches the ID in the DTO if it exists
        if (categoryDto.getId() != null && !categoryDto.getId().equals(id)) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
        
        // Set the ID from the path
        categoryDto.setId(id);
        
        CategoryDto updatedCategory = categoryService.updateCategory(id, categoryDto);
        
        if (updatedCategory == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        
        return new ResponseEntity<>(updatedCategory, HttpStatus.OK);
    }

    /**
     * Deletes a category
     *
     * @param id Category ID to delete
     * @return ResponseEntity with no content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategory(@PathVariable Long id) {
        logger.info("Deleting category with ID: " + id);
        
        // Check if category exists before attempting deletion
        CategoryDto existingCategory = categoryService.getCategoryById(id);
        if (existingCategory == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        
        categoryService.deleteCategory(id);
        
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    /**
     * Retrieves the hierarchical structure of categories
     *
     * @return ResponseEntity containing the category hierarchy
     */
    @GetMapping("/hierarchy")
    public ResponseEntity<List<CategoryDto>> getCategoryHierarchy() {
        logger.info("Retrieving category hierarchy");
        
        List<CategoryDto> categoryHierarchy = categoryService.getCategoryHierarchy();
        return new ResponseEntity<>(categoryHierarchy, HttpStatus.OK);
    }
    
    /**
     * Retrieves all subcategories for a specific parent category
     *
     * @param parentId Parent category ID
     * @return ResponseEntity containing list of subcategories
     */
    @GetMapping("/subcategories/{parentId}")
    public ResponseEntity<List<CategoryDto>> getSubcategories(@PathVariable Long parentId) {
        logger.info("Retrieving subcategories for parent category ID: " + parentId);
        
        List<CategoryDto> subcategories = categoryService.getSubcategoriesByParentId(parentId);
        return new ResponseEntity<>(subcategories, HttpStatus.OK);
    }
    
    /**
     * Handles bulk operations on categories (medium complexity feature)
     * 
     * @param categoryDtos List of category DTOs for batch processing
     * @return ResponseEntity containing processed categories
     */
    @PostMapping("/bulk")
    public ResponseEntity<List<CategoryDto>> bulkProcessCategories(@RequestBody List<CategoryDto> categoryDtos) {
        logger.info("Processing bulk category operations, count: " + categoryDtos.size());
        
        // Validate input
        if (categoryDtos == null || categoryDtos.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
        
        // TODO: Implement proper bulk processing with transaction support
        List<CategoryDto> processedCategories = categoryService.bulkProcessCategories(categoryDtos);
        return new ResponseEntity<>(processedCategories, HttpStatus.OK);
    }
}