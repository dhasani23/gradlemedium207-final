package com.gradlemedium207.productcatalog.model;

import com.gradlemedium207.common.entity.BaseEntity;

import javax.persistence.*;
import java.util.HashSet;
import java.util.Set;

/**
 * Category entity representing hierarchical product categories.
 * This entity supports a tree-like structure where categories can have parent categories
 * and multiple sub-categories, enabling a flexible category hierarchy system.
 */
@Entity
@Table(name = "categories")
public class Category extends BaseEntity {

    @Column(name = "name", nullable = false, length = 100)
    private String name;
    
    @Column(name = "description", length = 500)
    private String description;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_category_id")
    private Category parentCategory;
    
    @OneToMany(mappedBy = "parentCategory", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Category> subCategories = new HashSet<>();
    
    @Column(name = "is_active")
    private Boolean isActive = true;
    
    @Column(name = "sort_order")
    private Integer sortOrder;
    
    /**
     * Default constructor
     */
    public Category() {
    }
    
    /**
     * Constructor with name
     * 
     * @param name The name of the category
     */
    public Category(String name) {
        this.name = name;
        this.isActive = true;
    }
    
    /**
     * Constructor with name and description
     * 
     * @param name The name of the category
     * @param description The description of the category
     */
    public Category(String name, String description) {
        this.name = name;
        this.description = description;
        this.isActive = true;
    }
    
    /**
     * Get the category name
     * 
     * @return The category name
     */
    public String getName() {
        return name;
    }
    
    /**
     * Set the category name
     * 
     * @param name The category name to set
     */
    public void setName(String name) {
        this.name = name;
    }
    
    /**
     * Get the category description
     * 
     * @return The category description
     */
    public String getDescription() {
        return description;
    }
    
    /**
     * Set the category description
     * 
     * @param description The description to set
     */
    public void setDescription(String description) {
        this.description = description;
    }
    
    /**
     * Get the parent category
     * 
     * @return The parent category or null if this is a root category
     */
    public Category getParentCategory() {
        return parentCategory;
    }
    
    /**
     * Set the parent category
     * 
     * @param parentCategory The parent category to set
     */
    public void setParentCategory(Category parentCategory) {
        this.parentCategory = parentCategory;
    }
    
    /**
     * Get all sub-categories
     * 
     * @return A set of sub-categories
     */
    public Set<Category> getSubCategories() {
        return subCategories;
    }
    
    /**
     * Set sub-categories
     * 
     * @param subCategories The set of sub-categories to set
     */
    public void setSubCategories(Set<Category> subCategories) {
        this.subCategories = subCategories;
    }
    
    /**
     * Add a sub-category to this category
     * 
     * @param subCategory The sub-category to add
     */
    public void addSubCategory(Category subCategory) {
        if (subCategory == null) {
            return;
        }
        
        // Set the parent-child relationship
        subCategory.setParentCategory(this);
        this.subCategories.add(subCategory);
    }
    
    /**
     * Remove a sub-category from this category
     * 
     * @param subCategory The sub-category to remove
     */
    public void removeSubCategory(Category subCategory) {
        if (subCategory == null) {
            return;
        }
        
        // Remove the parent-child relationship
        subCategory.setParentCategory(null);
        this.subCategories.remove(subCategory);
    }
    
    /**
     * Check if the category is active
     * 
     * @return True if the category is active, false otherwise
     */
    public Boolean getIsActive() {
        return isActive;
    }
    
    /**
     * Set the active status of the category
     * 
     * @param isActive The active status to set
     */
    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }
    
    /**
     * Get the sort order of the category
     * 
     * @return The sort order value
     */
    public Integer getSortOrder() {
        return sortOrder;
    }
    
    /**
     * Set the sort order of the category
     * 
     * @param sortOrder The sort order value to set
     */
    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }
    
    /**
     * Get category ID (inherited from BaseEntity)
     * 
     * @return The category ID
     */
    @Override
    public Long getId() {
        return super.getId();
    }
    
    /**
     * Check if this is a root category
     * 
     * @return True if this is a root category (no parent), false otherwise
     */
    public boolean isRootCategory() {
        return this.parentCategory == null;
    }
    
    /**
     * Check if this category has sub-categories
     * 
     * @return True if this category has sub-categories, false otherwise
     */
    public boolean hasSubCategories() {
        return this.subCategories != null && !this.subCategories.isEmpty();
    }
    
    /**
     * Returns a string representation of the category
     * 
     * @return String representation of the category
     */
    @Override
    public String toString() {
        return "Category{" +
                "id=" + getId() +
                ", name='" + name + '\'' +
                ", isActive=" + isActive +
                ", sortOrder=" + sortOrder +
                '}';
    }
    
    /**
     * Generate hash code based on the ID and name
     * 
     * @return Hash code for this category
     */
    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getId() == null) ? 0 : getId().hashCode());
        result = prime * result + ((name == null) ? 0 : name.hashCode());
        return result;
    }
    
    /**
     * Check if this category equals another object
     * 
     * @param obj Object to compare with
     * @return True if the objects are equal, false otherwise
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        
        Category other = (Category) obj;
        
        // If IDs are available, compare by ID
        if (getId() != null && other.getId() != null) {
            return getId().equals(other.getId());
        }
        
        // Otherwise compare by name
        return name != null && name.equals(other.name);
    }
}