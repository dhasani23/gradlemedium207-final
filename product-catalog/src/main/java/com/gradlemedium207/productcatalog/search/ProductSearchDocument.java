package com.gradlemedium207.productcatalog.search;

import com.gradlemedium207.productcatalog.model.Product;

import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldIndex;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Elasticsearch document class for product search indexing.
 * This document contains all searchable fields from a product and is optimized for
 * Elasticsearch indexing and search operations.
 */
@Document(indexName = "products")
public class ProductSearchDocument {

    @Id
    private String id;

    @Field(type = FieldType.String, analyzer = "standard")
    private String name;

    @Field(type = FieldType.String)
    private String description;

    @Field(type = FieldType.String, index = FieldIndex.not_analyzed)
    private String sku;

    @Field(type = FieldType.Double)
    private BigDecimal price;

    @Field(type = FieldType.String, index = FieldIndex.not_analyzed)
    private String categoryName;

    @Field(type = FieldType.String, index = FieldIndex.not_analyzed)
    private String brand;

    @Field(type = FieldType.String, index = FieldIndex.not_analyzed)
    private List<String> tags = new ArrayList<>();

    @Field(type = FieldType.Object)
    private Map<String, Object> attributes = new HashMap<>();

    @Field(type = FieldType.Double)
    private Double averageRating;

    @Field(type = FieldType.Integer)
    private Integer reviewCount;

    /**
     * Default constructor for Spring Data Elasticsearch
     */
    public ProductSearchDocument() {
        // Required by Spring Data Elasticsearch
    }

    /**
     * Create a ProductSearchDocument from a Product entity
     * 
     * @param product The product entity to convert
     */
    public ProductSearchDocument(Product product) {
        // TODO: Implement conversion from Product entity to ProductSearchDocument
        // This would typically map fields from the Product to this document
    }

    /**
     * Get product ID
     * 
     * @return the product ID
     */
    public String getId() {
        return id;
    }

    /**
     * Set product ID
     * 
     * @param id the product ID to set
     */
    public void setId(String id) {
        this.id = id;
    }

    /**
     * Get product name
     * 
     * @return the product name
     */
    public String getName() {
        return name;
    }

    /**
     * Set product name
     * 
     * @param name the product name to set
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Get product price
     * 
     * @return the product price
     */
    public BigDecimal getPrice() {
        return price;
    }

    /**
     * Set product price
     * 
     * @param price the product price to set
     */
    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    /**
     * Get product description
     * 
     * @return the product description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Set product description
     * 
     * @param description the product description to set
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Get product SKU
     * 
     * @return the product SKU
     */
    public String getSku() {
        return sku;
    }

    /**
     * Set product SKU
     * 
     * @param sku the product SKU to set
     */
    public void setSku(String sku) {
        this.sku = sku;
    }

    /**
     * Get category name
     * 
     * @return the category name
     */
    public String getCategoryName() {
        return categoryName;
    }

    /**
     * Set category name
     * 
     * @param categoryName the category name to set
     */
    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    /**
     * Get product brand
     * 
     * @return the product brand
     */
    public String getBrand() {
        return brand;
    }

    /**
     * Set product brand
     * 
     * @param brand the product brand to set
     */
    public void setBrand(String brand) {
        this.brand = brand;
    }

    /**
     * Get product tags
     * 
     * @return the product tags
     */
    public List<String> getTags() {
        return tags;
    }

    /**
     * Set product tags
     * 
     * @param tags the product tags to set
     */
    public void setTags(List<String> tags) {
        this.tags = tags;
    }

    /**
     * Get product attributes
     * 
     * @return the product attributes
     */
    public Map<String, Object> getAttributes() {
        return attributes;
    }

    /**
     * Set product attributes
     * 
     * @param attributes the product attributes to set
     */
    public void setAttributes(Map<String, Object> attributes) {
        this.attributes = attributes;
    }

    /**
     * Get average product rating
     * 
     * @return the average product rating
     */
    public Double getAverageRating() {
        return averageRating;
    }

    /**
     * Set average product rating
     * 
     * @param averageRating the average product rating to set
     */
    public void setAverageRating(Double averageRating) {
        this.averageRating = averageRating;
    }

    /**
     * Get total review count
     * 
     * @return the total review count
     */
    public Integer getReviewCount() {
        return reviewCount;
    }

    /**
     * Set total review count
     * 
     * @param reviewCount the total review count to set
     */
    public void setReviewCount(Integer reviewCount) {
        this.reviewCount = reviewCount;
    }

    /**
     * Add a tag to the product tags list
     * 
     * @param tag The tag to add
     * @return true if the tag was added
     */
    public boolean addTag(String tag) {
        if (tag != null && !tag.isEmpty() && !tags.contains(tag)) {
            return tags.add(tag);
        }
        return false;
    }

    /**
     * Add an attribute to the product attributes map
     * 
     * @param key The attribute key
     * @param value The attribute value
     */
    public void addAttribute(String key, Object value) {
        if (key != null && !key.isEmpty()) {
            attributes.put(key, value);
        }
    }

    @Override
    public String toString() {
        return "ProductSearchDocument{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", sku='" + sku + '\'' +
                ", price=" + price +
                ", categoryName='" + categoryName + '\'' +
                ", brand='" + brand + '\'' +
                ", averageRating=" + averageRating +
                ", reviewCount=" + reviewCount +
                '}';
    }

    // FIXME: Consider adding mapping methods to convert between Product entity and this document
    // for better encapsulation of the conversion logic
}