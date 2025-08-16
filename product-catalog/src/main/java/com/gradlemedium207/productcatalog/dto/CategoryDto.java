package com.gradlemedium207.productcatalog.dto;

import java.util.ArrayList;
import java.util.List;

/**
 * Data transfer object for category information.
 * Represents category data for transfer between service layer and controllers.
 * Used in the product-catalog module for managing product categories.
 */
public class CategoryDto {

    private Long id;
    private String name;
    private String description;
    private Long parentCategoryId;
    private List<CategoryDto> subCategories = new ArrayList<>();
    private Boolean isActive;
    private Integer sortOrder;

    /**
     * Default constructor
     */
    public CategoryDto() {
        // Default constructor required for serialization/deserialization
    }

    /**
     * Constructor with main fields
     *
     * @param id Category identifier
     * @param name Category name
     * @param description Category description
     */
    public CategoryDto(Long id, String name, String description) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.isActive = true; // Default to active
    }

    /**
     * Get category ID
     *
     * @return The category ID
     */
    public Long getId() {
        return id;
    }

    /**
     * Set category ID
     *
     * @param id The category ID
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Get category name
     *
     * @return The category name
     */
    public String getName() {
        return name;
    }

    /**
     * Set category name
     *
     * @param name The category name
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Get category description
     * 
     * @return The category description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Set category description
     * 
     * @param description The category description
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Get parent category ID
     *
     * @return The parent category ID
     */
    public Long getParentCategoryId() {
        return parentCategoryId;
    }

    /**
     * Set parent category ID
     *
     * @param parentCategoryId The parent category ID
     */
    public void setParentCategoryId(Long parentCategoryId) {
        this.parentCategoryId = parentCategoryId;
    }

    /**
     * Get sub-categories
     *
     * @return The list of sub-categories
     */
    public List<CategoryDto> getSubCategories() {
        return subCategories;
    }

    /**
     * Set sub-categories
     *
     * @param subCategories The list of sub-categories
     */
    public void setSubCategories(List<CategoryDto> subCategories) {
        this.subCategories = subCategories;
    }

    /**
     * Add a sub-category to this category
     *
     * @param subCategory The sub-category to add
     */
    public void addSubCategory(CategoryDto subCategory) {
        if (this.subCategories == null) {
            this.subCategories = new ArrayList<>();
        }
        this.subCategories.add(subCategory);
    }

    /**
     * Get category active status
     *
     * @return The active status
     */
    public Boolean getIsActive() {
        return isActive;
    }

    /**
     * Set category active status
     *
     * @param isActive The active status
     */
    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    /**
     * Get category sort order
     *
     * @return The sort order
     */
    public Integer getSortOrder() {
        return sortOrder;
    }

    /**
     * Set category sort order
     *
     * @param sortOrder The sort order
     */
    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    /**
     * Check if this is a root category (no parent)
     * 
     * @return true if this is a root category, false otherwise
     */
    public boolean isRootCategory() {
        return this.parentCategoryId == null;
    }

    /**
     * Check if this category has sub-categories
     *
     * @return true if this category has sub-categories, false otherwise
     */
    public boolean hasSubCategories() {
        return this.subCategories != null && !this.subCategories.isEmpty();
    }

    @Override
    public String toString() {
        return "CategoryDto{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", parentCategoryId=" + parentCategoryId +
                ", subCategoriesCount=" + (subCategories != null ? subCategories.size() : 0) +
                ", isActive=" + isActive +
                ", sortOrder=" + sortOrder +
                '}';
    }
}