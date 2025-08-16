package com.gradlemedium207.productcatalog.service;

import com.gradlemedium207.productcatalog.dto.CategoryDto;
import com.gradlemedium207.productcatalog.mapper.CategoryMapper;
import com.gradlemedium207.productcatalog.model.Category;
import com.gradlemedium207.productcatalog.repository.CategoryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for category management including hierarchy operations
 * This service provides functionality for managing product categories
 * including creating, updating, deleting and retrieving categories,
 * as well as handling category hierarchy operations.
 */
@Service
public class CategoryService {

    private static final Logger logger = LoggerFactory.getLogger(CategoryService.class);

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;

    @Autowired
    public CategoryService(CategoryRepository categoryRepository, CategoryMapper categoryMapper) {
        this.categoryRepository = categoryRepository;
        this.categoryMapper = categoryMapper;
    }

    /**
     * Get all categories
     *
     * @return List of all category DTOs
     */
    @Transactional(readOnly = true)
    public List<CategoryDto> getAllCategories() {
        logger.debug("Getting all categories");
        List<Category> categories = categoryRepository.findAll();
        return categoryMapper.toDtoList(categories);
    }

    /**
     * Get category by ID
     *
     * @param id Category ID
     * @return Category DTO
     * @throws NoSuchElementException if category not found
     */
    @Transactional(readOnly = true)
    public CategoryDto getCategoryById(Long id) {
        logger.debug("Getting category with id: {}", id);
        Category category = categoryRepository.findOne(id);
        if (category == null) {
            throw new NoSuchElementException("Category not found with ID: " + id);
        }
        return categoryMapper.toDto(category);
    }

    /**
     * Create a new category
     *
     * @param categoryDto Category DTO
     * @return Created category DTO
     */
    @Transactional
    public CategoryDto createCategory(CategoryDto categoryDto) {
        logger.debug("Creating new category: {}", categoryDto.getName());
        
        // Check if parent category exists if parent ID is provided
        if (categoryDto.getParentCategoryId() != null) {
            validateParentCategory(categoryDto.getParentCategoryId());
        }
        
        Category category = categoryMapper.toEntity(categoryDto);
        
        // Set parent category if parent ID is provided
        if (categoryDto.getParentCategoryId() != null) {
            Category parentCategory = categoryRepository.findOne(categoryDto.getParentCategoryId());
            if (parentCategory == null) {
                throw new NoSuchElementException("Parent category not found with ID: " + categoryDto.getParentCategoryId());
            }
            category.setParentCategory(parentCategory);
        }
        
        category = categoryRepository.save(category);
        return categoryMapper.toDto(category);
    }

    /**
     * Update an existing category
     *
     * @param id Category ID
     * @param categoryDto Category DTO
     * @return Updated category DTO
     * @throws NoSuchElementException if category not found
     * @throws IllegalArgumentException if circular reference detected
     */
    @Transactional
    public CategoryDto updateCategory(Long id, CategoryDto categoryDto) {
        logger.debug("Updating category with id: {}", id);
        
        Category existingCategory = categoryRepository.findOne(id);
        if (existingCategory == null) {
            throw new NoSuchElementException("Category not found with ID: " + id);
        }
        
        // Check for circular reference if parent category is being set
        if (categoryDto.getParentCategoryId() != null) {
            if (!validateCategoryHierarchy(id, categoryDto.getParentCategoryId())) {
                throw new IllegalArgumentException("Circular category reference detected");
            }
            
            Category parentCategory = categoryRepository.findOne(categoryDto.getParentCategoryId());
            if (parentCategory == null) {
                throw new NoSuchElementException("Parent category not found with ID: " + categoryDto.getParentCategoryId());
            }
            existingCategory.setParentCategory(parentCategory);
        } else {
            existingCategory.setParentCategory(null);
        }
        
        // Update the category fields
        existingCategory.setName(categoryDto.getName());
        existingCategory.setDescription(categoryDto.getDescription());
        existingCategory.setIsActive(categoryDto.getIsActive());
        existingCategory.setSortOrder(categoryDto.getSortOrder());
        
        existingCategory = categoryRepository.save(existingCategory);
        return categoryMapper.toDto(existingCategory);
    }

    /**
     * Delete a category
     *
     * @param id Category ID
     * @throws NoSuchElementException if category not found
     * @throws IllegalStateException if category has subcategories or products
     */
    @Transactional
    public void deleteCategory(Long id) {
        logger.debug("Deleting category with id: {}", id);
        
        Category category = categoryRepository.findOne(id);
        if (category == null) {
            throw new NoSuchElementException("Category not found with ID: " + id);
        }
        
        // Check if category has sub-categories
        List<Category> subCategories = categoryRepository.findByParentCategoryId(id);
        if (!subCategories.isEmpty()) {
            throw new IllegalStateException("Cannot delete category that has sub-categories");
        }
        
        // TODO: Check if category has products before deleting
        // This would require injecting the ProductRepository which would create a circular dependency
        // Consider using an event-based approach or restructuring the dependencies
        
        categoryRepository.delete(category);
    }

    /**
     * Get category hierarchy
     *
     * @return List of root category DTOs with nested sub-categories
     */
    @Transactional(readOnly = true)
    public List<CategoryDto> getCategoryHierarchy() {
        logger.debug("Getting category hierarchy");
        
        // Get all root categories (categories with no parent)
        List<Category> rootCategories = categoryRepository.findByParentCategoryIsNull();
        
        // Build the hierarchy and convert to DTOs
        return categoryMapper.toDtoHierarchy(rootCategories);
    }

    /**
     * Get sub-categories of a parent category
     *
     * @param parentId Parent category ID
     * @return List of sub-category DTOs
     * @throws NoSuchElementException if parent category not found
     */
    @Transactional(readOnly = true)
    public List<CategoryDto> getSubCategories(Long parentId) {
        logger.debug("Getting sub-categories for parent id: {}", parentId);
        
        // Verify parent category exists
        validateParentCategory(parentId);
        
        List<Category> subCategories = categoryRepository.findByParentCategoryId(parentId);
        return categoryMapper.toDtoList(subCategories);
    }

    /**
     * Validate category hierarchy to prevent circular references
     *
     * @param categoryId Category ID
     * @param parentId Parent category ID
     * @return true if hierarchy is valid, false if circular reference detected
     */
    @Transactional(readOnly = true)
    public boolean validateCategoryHierarchy(Long categoryId, Long parentId) {
        logger.debug("Validating category hierarchy for category {} and parent {}", categoryId, parentId);
        
        // Base case: if they are the same, it's a direct circular reference
        if (categoryId.equals(parentId)) {
            return false;
        }
        
        // Check if the parent ID matches the category or any of its ancestors
        Category parentCategory = categoryRepository.findOne(parentId);
        if (parentCategory == null) {
            return true; // Parent doesn't exist, no circular reference
        }
        
        Set<Long> ancestorIds = new HashSet<>();
        
        // Traverse up the hierarchy to check for circular references
        while (parentCategory != null) {
            if (categoryId.equals(parentCategory.getId())) {
                return false; // Circular reference found
            }
            
            // Prevent infinite loop if there's already a circular reference in the DB
            if (!ancestorIds.add(parentCategory.getId())) {
                return false; // Duplicate ancestor found (existing circular reference)
            }
            
            parentCategory = parentCategory.getParentCategory();
        }
        
        return true; // No circular reference found
    }
    
    /**
     * Helper method to validate that a parent category exists
     * 
     * @param parentId Parent category ID
     * @throws NoSuchElementException if parent category not found
     */
    private void validateParentCategory(Long parentId) {
        if (!categoryRepository.exists(parentId)) {
            throw new NoSuchElementException("Parent category not found with ID: " + parentId);
        }
    }
    
    /**
     * Find active categories ordered by sort order
     * 
     * @return List of active category DTOs
     */
    @Transactional(readOnly = true)
    public List<CategoryDto> getActiveCategories() {
        logger.debug("Getting active categories ordered by sort order");
        List<Category> activeCategories = categoryRepository.findByIsActiveTrueOrderBySortOrder();
        return categoryMapper.toDtoList(activeCategories);
    }
    
    /**
     * Find category by name
     * 
     * @param name Category name
     * @return Category DTO or null if not found
     */
    @Transactional(readOnly = true)
    public CategoryDto findByName(String name) {
        logger.debug("Finding category by name: {}", name);
        Category category = categoryRepository.findByName(name);
        return category != null ? categoryMapper.toDto(category) : null;
    }
    
    /**
     * Check if a category with the specified name already exists
     * 
     * @param name Category name
     * @return true if a category with the name exists, false otherwise
     */
    @Transactional(readOnly = true)
    public boolean categoryNameExists(String name) {
        return categoryRepository.findByName(name) != null;
    }
    
    /**
     * Check if a category with the specified ID exists
     * 
     * @param id Category ID
     * @return true if a category with the ID exists, false otherwise
     */
    @Transactional(readOnly = true)
    public boolean categoryExists(Long id) {
        return categoryRepository.exists(id);
    }
    
    /**
     * Get the Category entity by ID - internal use only
     * 
     * @param id Category ID
     * @return Category entity or null if not found
     */
    @Transactional(readOnly = true)
    public Category getCategoryEntityById(Long id) {
        return categoryRepository.findOne(id);
    }
    
    /**
     * Get subcategories by parent ID
     * 
     * @param parentId The parent category ID
     * @return List of subcategory DTOs
     */
    @Transactional(readOnly = true)
    public List<CategoryDto> getSubcategoriesByParentId(Long parentId) {
        List<Category> subCategories = categoryRepository.findByParentCategoryId(parentId);
        return categoryMapper.toDtoList(subCategories);
    }
    
    /**
     * Process multiple categories in bulk
     * 
     * @param categoryDtos List of category DTOs to process
     * @return List of processed category DTOs
     */
    @Transactional
    public List<CategoryDto> bulkProcessCategories(List<CategoryDto> categoryDtos) {
        if (categoryDtos == null || categoryDtos.isEmpty()) {
            return Collections.emptyList();
        }
        
        List<Category> processedCategories = new ArrayList<>();
        
        for (CategoryDto dto : categoryDtos) {
            Category category;
            
            // Create or update based on whether ID is present
            if (dto.getId() == null) {
                // New category
                category = categoryMapper.toEntity(dto);
                
                // Set parent if specified
                if (dto.getParentCategoryId() != null) {
                    Category parentCategory = categoryRepository.findOne(dto.getParentCategoryId());
                    category.setParentCategory(parentCategory);
                }
            } else {
                // Update existing category
                category = categoryRepository.findOne(dto.getId());
                if (category == null) {
                    // Skip this one if not found
                    logger.warn("Category not found with ID: {}", dto.getId());
                    continue;
                }
                
                // Update fields
                category.setName(dto.getName());
                category.setDescription(dto.getDescription());
                category.setIsActive(dto.getIsActive());
                category.setSortOrder(dto.getSortOrder());
                
                // Update parent if specified
                if (dto.getParentCategoryId() != null) {
                    Category parentCategory = categoryRepository.findOne(dto.getParentCategoryId());
                    category.setParentCategory(parentCategory);
                } else {
                    category.setParentCategory(null);
                }
            }
            
            // Save and collect
            processedCategories.add(categoryRepository.save(category));
        }
        
        return categoryMapper.toDtoList(processedCategories);
    }
}