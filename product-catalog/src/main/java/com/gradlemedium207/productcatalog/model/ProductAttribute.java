package com.gradlemedium207.productcatalog.model;

import com.gradlemedium207.common.model.BaseEntity;

import javax.persistence.*;

/**
 * Entity for storing custom product attributes and their values.
 * 
 * This entity allows for dynamic and flexible attribute management for products,
 * enabling custom attributes to be defined and stored with different data types.
 * Each attribute is associated with a product and has a name, value, and type.
 */
@Entity
@Table(name = "product_attributes")
public class ProductAttribute extends BaseEntity {

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;
    
    @Column(name = "attribute_name", nullable = false)
    private String attributeName;
    
    @Column(name = "attribute_value", nullable = false, length = 1000)
    private String attributeValue;
    
    @Column(name = "attribute_type", nullable = false)
    private String attributeType;

    /**
     * Default constructor required by JPA
     */
    public ProductAttribute() {
        // Default constructor required by JPA
    }
    
    /**
     * Constructor with essential attribute fields
     * 
     * @param attributeName The name of the attribute
     * @param attributeValue The value of the attribute
     * @param attributeType The type of the attribute (STRING, NUMBER, BOOLEAN, etc.)
     */
    public ProductAttribute(String attributeName, String attributeValue, String attributeType) {
        this.attributeName = attributeName;
        this.attributeValue = attributeValue;
        this.attributeType = attributeType;
    }

    /**
     * Constructor with product and attribute fields
     * 
     * @param product The product this attribute belongs to
     * @param attributeName The name of the attribute
     * @param attributeValue The value of the attribute
     * @param attributeType The type of the attribute (STRING, NUMBER, BOOLEAN, etc.)
     */
    public ProductAttribute(Product product, String attributeName, String attributeValue, String attributeType) {
        this.product = product;
        this.attributeName = attributeName;
        this.attributeValue = attributeValue;
        this.attributeType = attributeType;
    }

    /**
     * Get attribute ID
     * 
     * @return The attribute ID
     */
    @Override
    public Long getId() {
        return super.getId();
    }
    
    /**
     * Get associated product
     * 
     * @return The associated product
     */
    public Product getProduct() {
        return product;
    }
    
    /**
     * Set associated product
     * 
     * @param product The product to associate with this attribute
     */
    public void setProduct(Product product) {
        this.product = product;
    }
    
    /**
     * Get attribute name
     * 
     * @return The attribute name
     */
    public String getAttributeName() {
        return attributeName;
    }
    
    /**
     * Set attribute name
     * 
     * @param attributeName The attribute name
     */
    public void setAttributeName(String attributeName) {
        this.attributeName = attributeName;
    }
    
    /**
     * Get attribute value
     * 
     * @return The attribute value
     */
    public String getAttributeValue() {
        return attributeValue;
    }
    
    /**
     * Set attribute value
     * 
     * @param attributeValue The attribute value
     */
    public void setAttributeValue(String attributeValue) {
        this.attributeValue = attributeValue;
    }
    
    /**
     * Get attribute type
     * 
     * @return The attribute type
     */
    public String getAttributeType() {
        return attributeType;
    }
    
    /**
     * Set attribute type
     * 
     * @param attributeType The attribute type
     */
    public void setAttributeType(String attributeType) {
        // TODO: Validate attribute type against a predefined set of valid types
        this.attributeType = attributeType;
    }
    
    /**
     * Get attribute name (alias for getAttributeName)
     * 
     * @return The attribute name
     */
    public String getName() {
        return getAttributeName();
    }
    
    /**
     * Set attribute name (alias for setAttributeName)
     * 
     * @param name The attribute name
     */
    public void setName(String name) {
        setAttributeName(name);
    }
    
    /**
     * Get attribute value (alias for getAttributeValue)
     * 
     * @return The attribute value
     */
    public String getValue() {
        return getAttributeValue();
    }
    
    /**
     * Set attribute value (alias for setAttributeValue)
     * 
     * @param value The attribute value
     */
    public void setValue(String value) {
        setAttributeValue(value);
    }

    /**
     * Helper method to convert attribute value to appropriate type based on attributeType
     * 
     * @return The converted attribute value
     */
    public Object getTypedValue() {
        // FIXME: This implementation needs to handle conversion errors and null values
        if (attributeValue == null) {
            return null;
        }
        
        switch (attributeType.toUpperCase()) {
            case "NUMBER":
                try {
                    return Double.parseDouble(attributeValue);
                } catch (NumberFormatException e) {
                    // Failed to parse as number
                    return attributeValue;
                }
            case "INTEGER":
                try {
                    return Integer.parseInt(attributeValue);
                } catch (NumberFormatException e) {
                    // Failed to parse as integer
                    return attributeValue;
                }
            case "BOOLEAN":
                return Boolean.parseBoolean(attributeValue);
            case "STRING":
            default:
                return attributeValue;
        }
    }
    
    @Override
    public String toString() {
        return "ProductAttribute{" +
                "id=" + getId() +
                ", attributeName='" + attributeName + '\'' +
                ", attributeValue='" + attributeValue + '\'' +
                ", attributeType='" + attributeType + '\'' +
                '}';
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        
        ProductAttribute that = (ProductAttribute) o;
        
        // If both have IDs, compare by ID
        if (getId() != null && that.getId() != null) {
            return getId().equals(that.getId());
        }
        
        // Otherwise compare by natural business key
        if (product != null && that.product != null && 
            attributeName != null && that.attributeName != null) {
            return product.equals(that.product) && 
                   attributeName.equals(that.attributeName);
        }
        
        return false;
    }
    
    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        
        // Use ID for hash code if available
        if (getId() != null) {
            return getId().hashCode();
        }
        
        // Otherwise use business key
        result = prime * result + ((product == null) ? 0 : product.hashCode());
        result = prime * result + ((attributeName == null) ? 0 : attributeName.hashCode());
        
        return result;
    }
}