package com.gradlemedium207.productcatalog.dto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Data Transfer Object for product search criteria and filters.
 * This class encapsulates all the parameters needed for filtering and searching products
 * in the product catalog. It supports text search, category filtering, price range filtering,
 * rating filtering, custom attribute filtering, and pagination.
 */
public class SearchCriteriaDto {

    /**
     * Free text search term for product search
     */
    private String searchTerm;
    
    /**
     * Category identifier for filtering products by category
     */
    private Long categoryId;
    
    /**
     * Brand name for filtering products by brand
     */
    private String brand;
    
    /**
     * Minimum price filter threshold
     */
    private BigDecimal minPrice;
    
    /**
     * Maximum price filter threshold
     */
    private BigDecimal maxPrice;
    
    /**
     * Minimum rating filter threshold (1.0 to 5.0)
     */
    private Double minRating;
    
    /**
     * Map of attribute name to value for custom attribute filtering
     */
    private Map<String, String> attributes;
    
    /**
     * Field name to sort results by (e.g., "price", "name", "rating")
     */
    private String sortBy;
    
    /**
     * Sort direction: "ASC" for ascending, "DESC" for descending
     */
    private String sortDirection;
    
    /**
     * Page number for pagination (zero-based)
     */
    private Integer page;
    
    /**
     * Number of results per page
     */
    private Integer size;
    
    /**
     * Tags for filtering products
     */
    private List<String> tags;

    /**
     * Default constructor
     */
    public SearchCriteriaDto() {
        // Default constructor required for serialization
        this.page = 0;
        this.size = 10;
        this.tags = new ArrayList<>();
    }
    
    /**
     * Get the search term
     * 
     * @return the search term
     */
    public String getSearchTerm() {
        return searchTerm;
    }

    /**
     * Set the search term
     * 
     * @param searchTerm the search term
     */
    public void setSearchTerm(String searchTerm) {
        this.searchTerm = searchTerm;
    }
    
    /**
     * Get the search query term - alias for getSearchTerm for API compatibility
     * 
     * @return the search query term
     */
    public String getQuery() {
        return searchTerm;
    }

    /**
     * Set the search query term - alias for setSearchTerm for API compatibility
     * 
     * @param query the search query term
     */
    public void setQuery(String query) {
        this.searchTerm = query;
    }

    /**
     * Get the category ID filter
     * 
     * @return the category ID
     */
    public Long getCategoryId() {
        return categoryId;
    }

    /**
     * Set the category ID filter
     * 
     * @param categoryId the category ID
     */
    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    /**
     * Get the brand filter
     * 
     * @return the brand name
     */
    public String getBrand() {
        return brand;
    }

    /**
     * Set the brand filter
     * 
     * @param brand the brand name
     */
    public void setBrand(String brand) {
        this.brand = brand;
    }

    /**
     * Get the minimum price filter
     * 
     * @return the minimum price
     */
    public BigDecimal getMinPrice() {
        return minPrice;
    }

    /**
     * Set the minimum price filter
     * 
     * @param minPrice the minimum price
     */
    public void setMinPrice(BigDecimal minPrice) {
        this.minPrice = minPrice;
    }

    /**
     * Get the maximum price filter
     * 
     * @return the maximum price
     */
    public BigDecimal getMaxPrice() {
        return maxPrice;
    }

    /**
     * Set the maximum price filter
     * 
     * @param maxPrice the maximum price
     */
    public void setMaxPrice(BigDecimal maxPrice) {
        this.maxPrice = maxPrice;
    }

    /**
     * Get the minimum rating filter
     * 
     * @return the minimum rating
     */
    public Double getMinRating() {
        return minRating;
    }

    /**
     * Set the minimum rating filter
     * 
     * @param minRating the minimum rating
     */
    public void setMinRating(Double minRating) {
        this.minRating = minRating;
    }

    /**
     * Get the attribute filters
     * 
     * @return map of attribute name to value
     */
    public Map<String, String> getAttributes() {
        return attributes;
    }

    /**
     * Set the attribute filters
     * 
     * @param attributes map of attribute name to value
     */
    public void setAttributes(Map<String, String> attributes) {
        this.attributes = attributes;
    }

    /**
     * Get the sort field
     * 
     * @return the field to sort by
     */
    public String getSortBy() {
        return sortBy;
    }

    /**
     * Set the sort field
     * 
     * @param sortBy the field to sort by
     */
    public void setSortBy(String sortBy) {
        this.sortBy = sortBy;
    }

    /**
     * Get the sort direction
     * 
     * @return the sort direction (ASC, DESC)
     */
    public String getSortDirection() {
        return sortDirection;
    }

    /**
     * Set the sort direction
     * 
     * @param sortDirection the sort direction (ASC, DESC)
     */
    public void setSortDirection(String sortDirection) {
        this.sortDirection = sortDirection;
    }

    /**
     * Get the page number
     * 
     * @return the page number
     */
    public Integer getPage() {
        return page;
    }

    /**
     * Set the page number
     * 
     * @param page the page number
     */
    public void setPage(Integer page) {
        this.page = page;
    }

    /**
     * Get the page size
     * 
     * @return the page size
     */
    public Integer getSize() {
        return size;
    }

    /**
     * Set the page size
     * 
     * @param size the page size
     */
    public void setSize(Integer size) {
        this.size = size;
    }
    
    /**
     * Get the tags for filtering
     * 
     * @return list of tag values
     */
    public List<String> getTags() {
        return tags;
    }
    
    /**
     * Set the tags for filtering
     * 
     * @param tags list of tag values
     */
    public void setTags(List<String> tags) {
        this.tags = tags;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        SearchCriteriaDto that = (SearchCriteriaDto) o;
        return Objects.equals(searchTerm, that.searchTerm) &&
                Objects.equals(categoryId, that.categoryId) &&
                Objects.equals(brand, that.brand) &&
                Objects.equals(minPrice, that.minPrice) &&
                Objects.equals(maxPrice, that.maxPrice) &&
                Objects.equals(minRating, that.minRating) &&
                Objects.equals(attributes, that.attributes) &&
                Objects.equals(sortBy, that.sortBy) &&
                Objects.equals(sortDirection, that.sortDirection) &&
                Objects.equals(page, that.page) &&
                Objects.equals(tags, that.tags) &&
                Objects.equals(size, that.size);
    }

    @Override
    public int hashCode() {
        return Objects.hash(searchTerm, categoryId, brand, minPrice, maxPrice, 
                           minRating, attributes, sortBy, sortDirection, page, size, tags);
    }

    @Override
    public String toString() {
        return "SearchCriteriaDto{" +
                "searchTerm='" + searchTerm + '\'' +
                ", categoryId=" + categoryId +
                ", brand='" + brand + '\'' +
                ", minPrice=" + minPrice +
                ", maxPrice=" + maxPrice +
                ", minRating=" + minRating +
                ", attributes=" + attributes +
                ", sortBy='" + sortBy + '\'' +
                ", sortDirection='" + sortDirection + '\'' +
                ", page=" + page +
                ", size=" + size +
                ", tags=" + tags +
                '}';
    }

    /**
     * Builder class for SearchCriteriaDto
     */
    public static class Builder {
        private final SearchCriteriaDto dto;

        public Builder() {
            dto = new SearchCriteriaDto();
        }

        public Builder withSearchTerm(String searchTerm) {
            dto.searchTerm = searchTerm;
            return this;
        }

        public Builder withCategoryId(Long categoryId) {
            dto.categoryId = categoryId;
            return this;
        }

        public Builder withBrand(String brand) {
            dto.brand = brand;
            return this;
        }

        public Builder withMinPrice(BigDecimal minPrice) {
            dto.minPrice = minPrice;
            return this;
        }

        public Builder withMaxPrice(BigDecimal maxPrice) {
            dto.maxPrice = maxPrice;
            return this;
        }

        public Builder withMinRating(Double minRating) {
            dto.minRating = minRating;
            return this;
        }

        public Builder withAttributes(Map<String, String> attributes) {
            dto.attributes = attributes;
            return this;
        }
        
        public Builder withTags(List<String> tags) {
            dto.tags = tags;
            return this;
        }

        public Builder withSortBy(String sortBy) {
            dto.sortBy = sortBy;
            return this;
        }

        public Builder withSortDirection(String sortDirection) {
            dto.sortDirection = sortDirection;
            return this;
        }

        public Builder withPage(Integer page) {
            dto.page = page;
            return this;
        }

        public Builder withSize(Integer size) {
            dto.size = size;
            return this;
        }

        public SearchCriteriaDto build() {
            return dto;
        }
    }

    /**
     * Creates a new builder for SearchCriteriaDto
     * 
     * @return a new builder instance
     */
    public static Builder builder() {
        return new Builder();
    }
}