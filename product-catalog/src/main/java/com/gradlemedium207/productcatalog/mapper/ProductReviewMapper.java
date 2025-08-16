package com.gradlemedium207.productcatalog.mapper;

import com.gradlemedium207.productcatalog.dto.ProductReviewDto;
import com.gradlemedium207.productcatalog.model.Product;
import com.gradlemedium207.productcatalog.model.ProductReview;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Mapper for converting between ProductReview entity and ProductReviewDto.
 * Handles the transformation of data between the persistence layer and the service/controller layers.
 */
@Component
public class ProductReviewMapper {

    /**
     * Convert a ProductReview entity to a ProductReviewDto
     *
     * @param productReview The product review entity to convert
     * @return The converted product review DTO, or null if input is null
     */
    public ProductReviewDto toDto(ProductReview productReview) {
        if (productReview == null) {
            return null;
        }

        ProductReviewDto dto = new ProductReviewDto();
        dto.setId(productReview.getId());
        
        // Set product ID if product is available
        if (productReview.getProduct() != null) {
            dto.setProductId(productReview.getProduct().getId());
        }
        
        dto.setUserId(productReview.getUserId());
        dto.setRating(productReview.getRating());
        dto.setReviewText(productReview.getReviewText());
        dto.setIsVerifiedPurchase(productReview.getIsVerifiedPurchase());
        dto.setIsApproved(productReview.getIsApproved());
        dto.setReviewDate(productReview.getReviewDate());
        
        return dto;
    }

    /**
     * Convert a ProductReviewDto to a ProductReview entity.
     * Note: This method requires the Product entity to be provided separately
     * as it's not included in the DTO.
     *
     * @param productReviewDto The product review DTO to convert
     * @return The converted product review entity, or null if input is null
     */
    public ProductReview toEntity(ProductReviewDto productReviewDto) {
        if (productReviewDto == null) {
            return null;
        }

        ProductReview entity = new ProductReview();
        
        // Only set ID for existing entities
        if (productReviewDto.getId() != null) {
            entity.setId(productReviewDto.getId());
        }
        
        // Note: Product must be set separately, as DTO only contains productId
        entity.setUserId(productReviewDto.getUserId());
        entity.setRating(productReviewDto.getRating());
        entity.setReviewText(productReviewDto.getReviewText());
        entity.setIsVerifiedPurchase(productReviewDto.getIsVerifiedPurchase());
        entity.setIsApproved(productReviewDto.getIsApproved());
        
        if (productReviewDto.getReviewDate() != null) {
            entity.setReviewDate(productReviewDto.getReviewDate());
        }
        
        return entity;
    }

    /**
     * Convert a list of ProductReview entities to a list of ProductReviewDto objects
     *
     * @param productReviews The list of product review entities to convert
     * @return The list of converted product review DTOs, or null if input is null
     */
    public List<ProductReviewDto> toDtoList(List<ProductReview> productReviews) {
        if (productReviews == null) {
            return null;
        }
        
        return productReviews.stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    /**
     * Update an existing ProductReview entity using data from a ProductReviewDto
     * This method is typically used when processing update operations to avoid
     * creating new entity instances for existing records.
     *
     * @param productReviewDto The DTO containing updated data
     * @param productReview The existing entity to update
     */
    public void updateEntityFromDto(ProductReviewDto productReviewDto, ProductReview productReview) {
        if (productReviewDto == null || productReview == null) {
            return;
        }
        
        // Only update fields that should be modifiable
        // Product association and review date typically shouldn't change
        
        if (productReviewDto.getUserId() != null) {
            productReview.setUserId(productReviewDto.getUserId());
        }
        
        if (productReviewDto.getRating() != null) {
            productReview.setRating(productReviewDto.getRating());
        }
        
        if (productReviewDto.getReviewText() != null) {
            productReview.setReviewText(productReviewDto.getReviewText());
        }
        
        if (productReviewDto.getIsVerifiedPurchase() != null) {
            productReview.setIsVerifiedPurchase(productReviewDto.getIsVerifiedPurchase());
        }
        
        if (productReviewDto.getIsApproved() != null) {
            productReview.setIsApproved(productReviewDto.getIsApproved());
        }
        
        // We intentionally don't update reviewDate here as it represents 
        // when the review was originally submitted
    }
    
    /**
     * Update an existing ProductReview entity using data from a ProductReviewDto
     * This method is typically used when processing update operations to avoid
     * creating new entity instances for existing records.
     *
     * @param existingReview The existing entity to update
     * @param reviewDto The DTO containing updated data
     */
    public void updateEntityFromDto(ProductReview existingReview, ProductReviewDto reviewDto) {
        updateEntityFromDto(reviewDto, existingReview);
    }
    
    /**
     * Helper method to convert a ProductReviewDto to a ProductReview entity
     * with an associated Product entity.
     *
     * @param productReviewDto The DTO to convert
     * @param product The associated product entity
     * @return The converted product review entity
     */
    public ProductReview toEntity(ProductReviewDto productReviewDto, Product product) {
        ProductReview entity = toEntity(productReviewDto);
        if (entity != null && product != null) {
            entity.setProduct(product);
        }
        return entity;
    }
    
    /**
     * Convert a list of ProductReviewDtos to a list of ProductReview entities
     * Note: This method requires a valid Product instance
     *
     * @param productReviewDtos The list of DTOs to convert
     * @param product The associated product entity
     * @return The list of converted entities
     */
    public List<ProductReview> toEntityList(List<ProductReviewDto> productReviewDtos, Product product) {
        if (productReviewDtos == null) {
            return null;
        }
        
        List<ProductReview> entities = new ArrayList<>(productReviewDtos.size());
        for (ProductReviewDto dto : productReviewDtos) {
            entities.add(toEntity(dto, product));
        }
        
        return entities;
    }
}