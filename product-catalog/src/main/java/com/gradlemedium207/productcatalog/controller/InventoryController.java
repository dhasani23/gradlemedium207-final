package com.gradlemedium207.productcatalog.controller;

import com.gradlemedium207.productcatalog.service.InventoryService;
import com.gradlemedium207.productcatalog.dto.InventoryDto;
import com.gradlemedium207.productcatalog.dto.ProductDto;
import com.gradlemedium207.common.dto.ResponseDto;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for inventory management operations.
 * Provides endpoints for viewing and updating product inventory levels,
 * reserving and releasing stock, and retrieving products with low stock.
 */
@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private static final Logger logger = LoggerFactory.getLogger(InventoryController.class);
    
    private final InventoryService inventoryService;
    
    /**
     * Constructor with dependency injection
     * 
     * @param inventoryService Inventory service dependency
     */
    @Autowired
    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }
    
    /**
     * Get inventory information for a specific product
     * 
     * @param productId ID of the product
     * @return ResponseEntity containing inventory information
     */
    @GetMapping("/product/{productId}")
    public ResponseEntity<InventoryDto> getInventoryByProductId(@PathVariable Long productId) {
        logger.debug("Getting inventory for product with ID: {}", productId);
        
        try {
            InventoryDto inventoryDto = inventoryService.getInventoryByProductId(productId);
            if (inventoryDto == null) {
                logger.warn("Inventory not found for product ID: {}", productId);
                return ResponseEntity.notFound().build();
            }
            
            logger.debug("Retrieved inventory for product ID: {}, stock quantity: {}", 
                        productId, inventoryDto.getStockQuantity());
            return ResponseEntity.ok(inventoryDto);
        } catch (Exception e) {
            logger.error("Error retrieving inventory for product ID: {}", productId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Update inventory information for a specific product
     * 
     * @param productId ID of the product
     * @param inventoryDto Updated inventory information
     * @return ResponseEntity containing updated inventory information
     */
    @PutMapping("/product/{productId}")
    public ResponseEntity<InventoryDto> updateInventory(
            @PathVariable Long productId,
            @RequestBody InventoryDto inventoryDto) {
        
        logger.debug("Updating inventory for product ID: {}", productId);
        
        // Validate input
        if (inventoryDto == null) {
            logger.warn("Invalid request - inventory data is null for product ID: {}", productId);
            return ResponseEntity.badRequest().build();
        }
        
        // Ensure product ID is consistent
        if (inventoryDto.getProductId() != null && !inventoryDto.getProductId().equals(productId)) {
            logger.warn("Product ID mismatch: URL has {}, but DTO has {}", 
                       productId, inventoryDto.getProductId());
            return ResponseEntity.badRequest().build();
        }
        
        // Set product ID from path variable
        inventoryDto.setProductId(productId);
        
        try {
            InventoryDto updatedInventory = inventoryService.updateInventory(productId, inventoryDto);
            logger.info("Inventory updated successfully for product ID: {}", productId);
            return ResponseEntity.ok(updatedInventory);
        } catch (IllegalArgumentException e) {
            logger.warn("Invalid inventory data for product ID: {}: {}", productId, e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            logger.error("Error updating inventory for product ID: {}", productId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Reserve stock for a specific product
     * 
     * @param productId ID of the product
     * @param quantity Quantity to reserve
     * @return ResponseEntity with Boolean indicating if reservation was successful
     */
    @PostMapping("/product/{productId}/reserve")
    public ResponseEntity<Boolean> reserveStock(
            @PathVariable Long productId,
            @RequestParam Integer quantity) {
        
        logger.debug("Reserving {} units for product ID: {}", quantity, productId);
        
        // Validate input
        if (quantity == null || quantity <= 0) {
            logger.warn("Invalid quantity for reservation: {}", quantity);
            return ResponseEntity.badRequest().build();
        }
        
        try {
            boolean reserved = inventoryService.reserveStock(productId, quantity);
            
            if (reserved) {
                logger.info("Successfully reserved {} units for product ID: {}", quantity, productId);
                return ResponseEntity.ok(true);
            } else {
                logger.warn("Insufficient stock to reserve {} units for product ID: {}", quantity, productId);
                return ResponseEntity.ok(false);
            }
        } catch (IllegalArgumentException e) {
            logger.warn("Invalid reservation request for product ID: {}: {}", productId, e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            logger.error("Error reserving stock for product ID: {}", productId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Release previously reserved stock for a specific product
     * 
     * @param productId ID of the product
     * @param quantity Quantity to release
     * @return ResponseEntity with no content if successful
     */
    @PostMapping("/product/{productId}/release")
    public ResponseEntity<Void> releaseStock(
            @PathVariable Long productId,
            @RequestParam Integer quantity) {
        
        logger.debug("Releasing {} units for product ID: {}", quantity, productId);
        
        // Validate input
        if (quantity == null || quantity <= 0) {
            logger.warn("Invalid quantity for release: {}", quantity);
            return ResponseEntity.badRequest().build();
        }
        
        try {
            inventoryService.releaseStock(productId, quantity);
            logger.info("Successfully released {} units for product ID: {}", quantity, productId);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            logger.warn("Invalid release request for product ID: {}: {}", productId, e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            logger.error("Error releasing stock for product ID: {}", productId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Get all products with inventory levels below their reorder threshold
     * 
     * @return ResponseEntity with list of products that have low stock
     */
    @GetMapping("/low-stock")
    public ResponseEntity<List<ProductDto>> getLowStockProducts() {
        logger.debug("Getting all products with low stock");
        
        try {
            List<ProductDto> lowStockProducts = inventoryService.getLowStockProducts();
            
            logger.info("Found {} products with low stock", lowStockProducts.size());
            return ResponseEntity.ok(lowStockProducts);
        } catch (Exception e) {
            logger.error("Error retrieving low stock products", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Get inventory statistics including total items, products with low stock, etc.
     * 
     * @return ResponseEntity with inventory statistics
     */
    // TODO: Implement inventory statistics endpoint
    
    /**
     * Adjust inventory levels in bulk for multiple products
     * 
     * @param inventoryUpdates List of inventory updates
     * @return ResponseEntity with results of bulk update operation
     */
    // TODO: Implement bulk inventory update endpoint
    
    /**
     * Error handler for inventory exceptions
     * 
     * @param ex The exception that was thrown
     * @return ResponseEntity with error details
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ResponseDto<Void>> handleException(Exception ex) {
        logger.error("Unhandled exception in inventory controller", ex);
        
        ResponseDto<Void> response = ResponseDto.error(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "An unexpected error occurred while processing your request",
                ex.getMessage());
        
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
}