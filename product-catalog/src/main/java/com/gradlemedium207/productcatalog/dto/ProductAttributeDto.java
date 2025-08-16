package com.gradlemedium207.productcatalog.dto;

/**
 * Data transfer object for product attribute information.
 * This class is used to transfer product attribute data between different layers
 * of the application without exposing the internal representation of the data.
 * 
 * @author gradlemedium207
 * @version 1.0
 */
public class ProductAttributeDto {
    
    // Fields
    private Long id;
    private String attributeName;
    private String attributeValue;
    private String attributeType;
    
    /**
     * Default constructor for ProductAttributeDto
     */
    public ProductAttributeDto() {
        // Default constructor
    }
    
    /**
     * Parameterized constructor for ProductAttributeDto
     * 
     * @param id The unique identifier for the product attribute
     * @param attributeName The name of the attribute
     * @param attributeValue The value of the attribute
     * @param attributeType The type of the attribute
     */
    public ProductAttributeDto(Long id, String attributeName, String attributeValue, String attributeType) {
        this.id = id;
        this.attributeName = attributeName;
        this.attributeValue = attributeValue;
        this.attributeType = attributeType;
    }
    
    /**
     * Get the attribute ID
     * 
     * @return The attribute ID
     */
    public Long getId() {
        return id;
    }
    
    /**
     * Set the attribute ID
     * 
     * @param id The attribute ID to set
     */
    public void setId(Long id) {
        this.id = id;
    }
    
    /**
     * Get the attribute name
     * 
     * @return The attribute name
     */
    public String getAttributeName() {
        return attributeName;
    }
    
    /**
     * Set the attribute name
     * 
     * @param attributeName The attribute name to set
     */
    public void setAttributeName(String attributeName) {
        this.attributeName = attributeName;
    }
    
    /**
     * Get the attribute value
     * 
     * @return The attribute value
     */
    public String getAttributeValue() {
        return attributeValue;
    }
    
    /**
     * Set the attribute value
     * 
     * @param attributeValue The attribute value to set
     */
    public void setAttributeValue(String attributeValue) {
        this.attributeValue = attributeValue;
    }
    
    /**
     * Get the attribute type
     * 
     * @return The attribute type
     */
    public String getAttributeType() {
        return attributeType;
    }
    
    /**
     * Set the attribute type
     * 
     * @param attributeType The attribute type to set
     */
    public void setAttributeType(String attributeType) {
        this.attributeType = attributeType;
    }
    
    /**
     * Get the attribute name (alias for getAttributeName)
     * 
     * @return The attribute name
     */
    public String getName() {
        return getAttributeName();
    }
    
    /**
     * Set the attribute name (alias for setAttributeName)
     * 
     * @param name The attribute name to set
     */
    public void setName(String name) {
        setAttributeName(name);
    }
    
    /**
     * Get the attribute value (alias for getAttributeValue)
     * 
     * @return The attribute value
     */
    public String getValue() {
        return getAttributeValue();
    }
    
    /**
     * Set the attribute value (alias for setAttributeValue)
     * 
     * @param value The attribute value to set
     */
    public void setValue(String value) {
        setAttributeValue(value);
    }
    
    @Override
    public String toString() {
        return "ProductAttributeDto{" +
                "id=" + id +
                ", attributeName='" + attributeName + '\'' +
                ", attributeValue='" + attributeValue + '\'' +
                ", attributeType='" + attributeType + '\'' +
                '}';
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        
        ProductAttributeDto that = (ProductAttributeDto) o;
        
        if (id != null ? !id.equals(that.id) : that.id != null) return false;
        if (attributeName != null ? !attributeName.equals(that.attributeName) : that.attributeName != null) return false;
        if (attributeValue != null ? !attributeValue.equals(that.attributeValue) : that.attributeValue != null)
            return false;
        return attributeType != null ? attributeType.equals(that.attributeType) : that.attributeType == null;
    }
    
    @Override
    public int hashCode() {
        int result = id != null ? id.hashCode() : 0;
        result = 31 * result + (attributeName != null ? attributeName.hashCode() : 0);
        result = 31 * result + (attributeValue != null ? attributeValue.hashCode() : 0);
        result = 31 * result + (attributeType != null ? attributeType.hashCode() : 0);
        return result;
    }
    
    /**
     * Builder class for ProductAttributeDto to support fluent interface pattern
     */
    public static class Builder {
        private Long id;
        private String attributeName;
        private String attributeValue;
        private String attributeType;
        
        public Builder id(Long id) {
            this.id = id;
            return this;
        }
        
        public Builder attributeName(String attributeName) {
            this.attributeName = attributeName;
            return this;
        }
        
        public Builder attributeValue(String attributeValue) {
            this.attributeValue = attributeValue;
            return this;
        }
        
        public Builder attributeType(String attributeType) {
            this.attributeType = attributeType;
            return this;
        }
        
        public ProductAttributeDto build() {
            return new ProductAttributeDto(id, attributeName, attributeValue, attributeType);
        }
    }
}