package com.gradlemedium207.productcatalog.mapper;

import com.gradlemedium207.productcatalog.model.Category;
import com.gradlemedium207.productcatalog.dto.CategoryDto;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Mapper for converting between Category entity and CategoryDto.
 * This class provides methods to transform data between the domain and presentation layers
 * for the category hierarchy in the product catalog system.
 */
public class CategoryMapper {
    
    /**
     * Convert a Category entity to a CategoryDto
     *
     * @param category The Category entity to convert
     * @return The corresponding CategoryDto, or null if input is null
     */
    public CategoryDto toDto(Category category) {
        if (category == null) {
            return null;
        }
        
        CategoryDto categoryDto = new CategoryDto();
        categoryDto.setId(category.getId());
        categoryDto.setName(category.getName());
        categoryDto.setDescription(category.getDescription());
        categoryDto.setIsActive(category.getIsActive());
        categoryDto.setSortOrder(category.getSortOrder());
        
        // Handle parent relationship
        if (category.getParentCategory() != null) {
            categoryDto.setParentCategoryId(category.getParentCategory().getId());
        }
        
        // Note: We don't map subcategories here to avoid infinite recursion
        // They should be handled separately or using toDtoHierarchy
        
        return categoryDto;
    }
    
    /**
     * Convert a CategoryDto to a Category entity
     *
     * @param categoryDto The CategoryDto to convert
     * @return The corresponding Category entity, or null if input is null
     */
    public Category toEntity(CategoryDto categoryDto) {
        if (categoryDto == null) {
            return null;
        }
        
        Category category = new Category();
        
        // Only set ID if it's provided (for updates)
        if (categoryDto.getId() != null) {
            category.setId(categoryDto.getId());
        }
        
        category.setName(categoryDto.getName());
        category.setDescription(categoryDto.getDescription());
        category.setIsActive(categoryDto.getIsActive());
        category.setSortOrder(categoryDto.getSortOrder());
        
        // Note: parent relationship and subcategories need to be set separately
        // as they require database operations and can't be directly mapped
        
        return category;
    }
    
    /**
     * Convert a list of Category entities to a list of CategoryDto objects
     *
     * @param categories List of Category entities to convert
     * @return List of corresponding CategoryDto objects, or empty list if input is null
     */
    public List<CategoryDto> toDtoList(List<Category> categories) {
        if (categories == null) {
            return new ArrayList<>();
        }
        
        return categories.stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }
    
    /**
     * Convert a list of CategoryDto objects to a list of Category entities
     *
     * @param categoryDtos List of CategoryDto objects to convert
     * @return List of corresponding Category entities, or empty list if input is null
     */
    public List<Category> toEntityList(List<CategoryDto> categoryDtos) {
        if (categoryDtos == null) {
            return new ArrayList<>();
        }
        
        return categoryDtos.stream()
                .map(this::toEntity)
                .collect(Collectors.toList());
    }
    
    /**
     * Convert a Category hierarchy to a CategoryDto hierarchy.
     * This method handles nested categories properly.
     *
     * @param categories List of root Category entities in the hierarchy
     * @return List of CategoryDto objects with proper hierarchy, or empty list if input is null
     */
    public List<CategoryDto> toDtoHierarchy(List<Category> categories) {
        if (categories == null) {
            return new ArrayList<>();
        }
        
        // Filter out root categories only (those without parent)
        List<Category> rootCategories = categories.stream()
                .filter(Category::isRootCategory)
                .collect(Collectors.toList());
        
        // Convert root categories and their children recursively
        return rootCategories.stream()
                .map(this::buildCategoryHierarchy)
                .collect(Collectors.toList());
    }
    
    /**
     * Helper method to recursively build the category hierarchy
     *
     * @param category The Category entity to convert with its subcategory hierarchy
     * @return CategoryDto with populated subcategories
     */
    private CategoryDto buildCategoryHierarchy(Category category) {
        if (category == null) {
            return null;
        }
        
        // Convert the base category
        CategoryDto categoryDto = toDto(category);
        
        // Convert subcategories recursively
        Set<Category> subCategories = category.getSubCategories();
        if (subCategories != null && !subCategories.isEmpty()) {
            List<CategoryDto> subCategoryDtos = subCategories.stream()
                    .map(this::buildCategoryHierarchy)
                    .collect(Collectors.toList());
            categoryDto.setSubCategories(subCategoryDtos);
        }
        
        return categoryDto;
    }
    
    /**
     * Updates an existing Category entity with values from CategoryDto
     * This is useful for partial updates without creating new entity instances
     *
     * @param existingCategory The existing Category entity to update
     * @param categoryDto The CategoryDto containing new values
     * @return The updated Category entity
     */
    public Category updateEntityFromDto(Category existingCategory, CategoryDto categoryDto) {
        if (existingCategory == null || categoryDto == null) {
            return existingCategory;
        }
        
        // Only update non-null fields from DTO
        if (categoryDto.getName() != null) {
            existingCategory.setName(categoryDto.getName());
        }
        if (categoryDto.getDescription() != null) {
            existingCategory.setDescription(categoryDto.getDescription());
        }
        if (categoryDto.getIsActive() != null) {
            existingCategory.setIsActive(categoryDto.getIsActive());
        }
        if (categoryDto.getSortOrder() != null) {
            existingCategory.setSortOrder(categoryDto.getSortOrder());
        }
        
        // Note: parent relationship and subcategories need to be handled separately
        
        return existingCategory;
    }
    
    /**
     * Convert categories to flat list of DTOs (no hierarchy)
     * Useful when you need a simple list representation without parent-child relationships
     *
     * @param categories List of Category entities 
     * @return Flat list of CategoryDto objects
     */
    public List<CategoryDto> toFlatDtoList(List<Category> categories) {
        if (categories == null) {
            return new ArrayList<>();
        }
        
        return categories.stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }
}