package com.gradlemedium207.productcatalog.mapper;

import com.gradlemedium207.productcatalog.model.Product;
import com.gradlemedium207.productcatalog.dto.ProductDto;
import com.gradlemedium207.productcatalog.dto.CategoryDto;
import com.gradlemedium207.productcatalog.dto.ProductAttributeDto;
import com.gradlemedium207.productcatalog.model.ProductAttribute;
import com.gradlemedium207.productcatalog.search.ProductSearchDocument;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Mapper class responsible for converting between Product entity and ProductDto objects.
 * This class handles the bidirectional mapping between the domain model and data transfer objects.
 */
public class ProductMapper {

    /**
     * Converts a Product entity to a ProductDto.
     *
     * @param product The Product entity to convert
     * @return The corresponding ProductDto, or null if the input is null
     */
    public ProductDto toDto(Product product) {
        if (product == null) {
            return null;
        }

        ProductDto dto = new ProductDto();
        
        // Map basic properties
        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setDescription(product.getDescription());
        dto.setSku(product.getSku());
        dto.setPrice(product.getPrice());
        dto.setBrand(product.getBrand());
        dto.setWeight(product.getWeight());
        dto.setDimensions(product.getDimensions());
        dto.setIsActive(product.getIsActive());
        
        // Map category if present
        if (product.getCategory() != null) {
            CategoryDto categoryDto = new CategoryDto();
            categoryDto.setId(product.getCategory().getId());
            categoryDto.setName(product.getCategory().getName());
            dto.setCategory(categoryDto);
        }
        
        // Map attributes
        if (product.getAttributes() != null && !product.getAttributes().isEmpty()) {
            List<ProductAttributeDto> attributeDtos = new ArrayList<>();
            for (ProductAttribute attribute : product.getAttributes()) {
                ProductAttributeDto attributeDto = new ProductAttributeDto();
                attributeDto.setId(attribute.getId());
                attributeDto.setName(attribute.getName());
                attributeDto.setValue(attribute.getValue());
                attributeDtos.add(attributeDto);
            }
            dto.setAttributes(attributeDtos);
        }
        
        // TODO: Map additional fields like averageRating and reviewCount when review functionality is implemented
        
        return dto;
    }

    /**
     * Converts a ProductDto to a Product entity.
     *
     * @param productDto The ProductDto to convert
     * @return The corresponding Product entity, or null if the input is null
     */
    public Product toEntity(ProductDto productDto) {
        if (productDto == null) {
            return null;
        }
        
        Product product = new Product();
        
        // Map basic properties
        product.setId(productDto.getId());
        product.setName(productDto.getName());
        product.setDescription(productDto.getDescription());
        product.setSku(productDto.getSku());
        product.setPrice(productDto.getPrice());
        product.setBrand(productDto.getBrand());
        product.setWeight(productDto.getWeight());
        product.setDimensions(productDto.getDimensions());
        product.setIsActive(productDto.getIsActive());
        
        // FIXME: Properly handle Category mapping by looking up the existing category from repository
        // Currently only setting a skeleton Category which might cause issues with JPA relationships
        
        // Map attributes
        // Note: This creates new ProductAttribute instances, they won't be linked to existing database entities
        // A more sophisticated approach would be needed in a real application to handle this properly
        if (productDto.getAttributes() != null && !productDto.getAttributes().isEmpty()) {
            for (ProductAttributeDto attributeDto : productDto.getAttributes()) {
                ProductAttribute attribute = new ProductAttribute();
                attribute.setId(attributeDto.getId());
                attribute.setName(attributeDto.getName());
                attribute.setValue(attributeDto.getValue());
                attribute.setProduct(product);
                product.getAttributes().add(attribute);
            }
        }
        
        return product;
    }

    /**
     * Converts a list of Product entities to a list of ProductDtos.
     *
     * @param products The list of Product entities to convert
     * @return List of corresponding ProductDtos, or empty list if input is null
     */
    public List<ProductDto> toDtoList(List<Product> products) {
        if (products == null) {
            return new ArrayList<>();
        }
        
        return products.stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    /**
     * Converts a list of ProductDtos to a list of Product entities.
     *
     * @param productDtos The list of ProductDtos to convert
     * @return List of corresponding Product entities, or empty list if input is null
     */
    public List<Product> toEntityList(List<ProductDto> productDtos) {
        if (productDtos == null) {
            return new ArrayList<>();
        }
        
        return productDtos.stream()
                .map(this::toEntity)
                .collect(Collectors.toList());
    }

    /**
     * Updates an existing Product entity with data from a ProductDto.
     *
     * @param productDto The ProductDto containing the updated data
     * @param product The Product entity to update
     * @throws IllegalArgumentException if any of the inputs is null
     */
    public void updateEntityFromDto(ProductDto productDto, Product product) {
        if (productDto == null) {
            throw new IllegalArgumentException("ProductDto cannot be null");
        }
        
        if (product == null) {
            throw new IllegalArgumentException("Product entity cannot be null");
        }
        
        // Update basic properties
        if (productDto.getName() != null) {
            product.setName(productDto.getName());
        }
        
        if (productDto.getDescription() != null) {
            product.setDescription(productDto.getDescription());
        }
        
        if (productDto.getSku() != null) {
            product.setSku(productDto.getSku());
        }
        
        if (productDto.getPrice() != null) {
            product.setPrice(productDto.getPrice());
        }
        
        if (productDto.getBrand() != null) {
            product.setBrand(productDto.getBrand());
        }
        
        if (productDto.getWeight() != null) {
            product.setWeight(productDto.getWeight());
        }
        
        if (productDto.getDimensions() != null) {
            product.setDimensions(productDto.getDimensions());
        }
        
        if (productDto.getIsActive() != null) {
            product.setIsActive(productDto.getIsActive());
        }
        
        // TODO: Handle Category update properly
        
        // Handle attribute updates - more complex as we need to add/remove/update attributes
        if (productDto.getAttributes() != null && !productDto.getAttributes().isEmpty()) {
            updateProductAttributes(productDto.getAttributes(), product);
        }
    }
    
    /**
     * Helper method to update product attributes.
     * This handles the complex logic of adding, updating and removing attributes.
     *
     * @param attributeDtos List of attribute DTOs from the updated product
     * @param product The Product entity to update attributes on
     */
    private void updateProductAttributes(List<ProductAttributeDto> attributeDtos, Product product) {
        Set<ProductAttribute> existingAttributes = product.getAttributes();
        
        // Create a list to track attributes to be removed
        List<ProductAttribute> attributesToRemove = new ArrayList<>();
        
        // Update existing attributes and mark those to remove
        for (ProductAttribute existingAttribute : existingAttributes) {
            boolean found = false;
            
            for (ProductAttributeDto attributeDto : attributeDtos) {
                if (existingAttribute.getId() != null && 
                    existingAttribute.getId().equals(attributeDto.getId())) {
                    // Update existing attribute
                    existingAttribute.setName(attributeDto.getName());
                    existingAttribute.setValue(attributeDto.getValue());
                    found = true;
                    break;
                } else if (existingAttribute.getName().equals(attributeDto.getName())) {
                    // Match by name if ID is not available
                    existingAttribute.setValue(attributeDto.getValue());
                    found = true;
                    break;
                }
            }
            
            if (!found) {
                // This attribute is not in the updated list, mark for removal
                attributesToRemove.add(existingAttribute);
            }
        }
        
        // Remove attributes that are no longer in the list
        for (ProductAttribute attributeToRemove : attributesToRemove) {
            product.removeAttribute(attributeToRemove);
        }
        
        // Add new attributes
        for (ProductAttributeDto attributeDto : attributeDtos) {
            // If this is a new attribute (no ID) or it doesn't exist in the current set
            boolean isNewAttribute = attributeDto.getId() == null || 
                existingAttributes.stream().noneMatch(a -> 
                    attributeDto.getId().equals(a.getId()) || 
                    attributeDto.getName().equals(a.getName()));
            
            if (isNewAttribute) {
                ProductAttribute newAttribute = new ProductAttribute();
                newAttribute.setName(attributeDto.getName());
                newAttribute.setValue(attributeDto.getValue());
                product.addAttribute(newAttribute);
            }
        }
    }
    
    /**
     * Converts a ProductSearchDocument to a ProductDto.
     *
     * @param document The ProductSearchDocument to convert
     * @return The corresponding ProductDto, or null if the input is null
     */
    public ProductDto toDto(ProductSearchDocument document) {
        if (document == null) {
            return null;
        }

        ProductDto dto = new ProductDto();
        
        // Map basic properties from search document
        dto.setId(document.getId() != null ? Long.parseLong(document.getId()) : null);
        dto.setName(document.getName());
        dto.setDescription(document.getDescription());
        dto.setSku(document.getSku());
        dto.setPrice(document.getPrice());
        dto.setBrand(document.getBrand());
        
        // Create a minimal category DTO if category name is available
        if (document.getCategoryName() != null) {
            CategoryDto categoryDto = new CategoryDto();
            categoryDto.setName(document.getCategoryName());
            dto.setCategory(categoryDto);
        }
        
        // Map tags to attributes if available
        if (document.getTags() != null && !document.getTags().isEmpty()) {
            List<ProductAttributeDto> attributeDtos = new ArrayList<>();
            
            ProductAttributeDto tagsAttribute = new ProductAttributeDto();
            tagsAttribute.setName("tags");
            tagsAttribute.setValue(String.join(", ", document.getTags()));
            attributeDtos.add(tagsAttribute);
            
            dto.setAttributes(attributeDtos);
        }
        
        // Map rating information if available
        if (document.getAverageRating() != null) {
            dto.setAverageRating(document.getAverageRating());
        }
        
        if (document.getReviewCount() != null) {
            dto.setReviewCount(document.getReviewCount());
        }
        
        return dto;
    }
    
    /**
     * Converts a Product entity to a ProductSearchDocument.
     *
     * @param product The Product entity to convert
     * @return The corresponding ProductSearchDocument, or null if the input is null
     */
    public ProductSearchDocument toSearchDocument(Product product) {
        if (product == null) {
            return null;
        }
        
        ProductSearchDocument document = new ProductSearchDocument();
        
        // Map basic properties
        document.setId(product.getId().toString());
        document.setName(product.getName());
        document.setDescription(product.getDescription());
        document.setSku(product.getSku());
        document.setPrice(product.getPrice());
        document.setBrand(product.getBrand());
        
        // Map category if present
        if (product.getCategory() != null) {
            document.setCategoryName(product.getCategory().getName());
        }
        
        // Map attributes to tags and other fields
        if (product.getAttributes() != null && !product.getAttributes().isEmpty()) {
            for (ProductAttribute attribute : product.getAttributes()) {
                if ("tag".equals(attribute.getName()) || "tags".equals(attribute.getName())) {
                    // Split tags by comma and add them
                    String[] tags = attribute.getValue().split(",");
                    for (String tag : tags) {
                        document.addTag(tag.trim());
                    }
                } else {
                    // Add as a generic attribute
                    document.addAttribute(attribute.getName(), attribute.getValue());
                }
            }
        }
        
        return document;
    }
    
    /**
     * Converts a list of ProductSearchDocuments to a list of ProductDtos.
     *
     * @param documents The list of ProductSearchDocuments to convert
     * @return List of corresponding ProductDtos, or empty list if input is null
     */
    public List<ProductDto> toDtoFromSearchDocuments(List<ProductSearchDocument> documents) {
        if (documents == null) {
            return new ArrayList<>();
        }
        
        return documents.stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }
}