package com.gradlemedium207.productcatalog.service;

import com.gradlemedium207.productcatalog.dto.InventoryDto;
import com.gradlemedium207.productcatalog.dto.ProductDto;
import com.gradlemedium207.productcatalog.mapper.InventoryMapper;
import com.gradlemedium207.productcatalog.model.Inventory;
import com.gradlemedium207.productcatalog.model.Product;
import com.gradlemedium207.productcatalog.repository.InventoryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for inventory management and stock tracking.
 * 
 * This service handles inventory management operations including:
 * - Retrieving inventory information for products
 * - Updating inventory levels
 * - Reserving and releasing stock
 * - Identifying products with low stock
 * - Validating stock availability
 */
@Service
public class InventoryService {

    private static final Logger logger = LoggerFactory.getLogger(InventoryService.class);
    
    private final InventoryRepository inventoryRepository;
    private final InventoryMapper inventoryMapper;

    /**
     * Constructor with required dependencies
     * 
     * @param inventoryRepository Repository for inventory data access
     * @param inventoryMapper Mapper for converting between entity and DTO
     */
    @Autowired
    public InventoryService(InventoryRepository inventoryRepository, InventoryMapper inventoryMapper) {
        this.inventoryRepository = inventoryRepository;
        this.inventoryMapper = inventoryMapper;
    }

    /**
     * Get inventory information for a specific product by ID
     * 
     * @param productId Product ID to lookup
     * @return Inventory DTO with stock information
     * @throws RuntimeException If inventory not found for the product
     */
    @Transactional(readOnly = true)
    public InventoryDto getInventoryByProductId(Long productId) {
        logger.debug("Getting inventory for product ID: {}", productId);
        
        Inventory inventory = inventoryRepository.findByProductId(productId);
        if (inventory == null) {
            throw new RuntimeException("Inventory not found for product ID: " + productId);
        }
        
        return inventoryMapper.toDto(inventory);
    }

    /**
     * Update inventory information for a product
     * 
     * @param productId Product ID to update
     * @param inventoryDto Updated inventory data
     * @return Updated inventory DTO
     * @throws RuntimeException If inventory not found for the product
     */
    @Transactional
    public InventoryDto updateInventory(Long productId, InventoryDto inventoryDto) {
        logger.debug("Updating inventory for product ID: {}", productId);
        
        Inventory inventory = inventoryRepository.findByProductId(productId);
        if (inventory == null) {
            throw new RuntimeException("Inventory not found for product ID: " + productId);
        }
        
        // Update inventory with values from DTO
        inventoryMapper.updateEntityFromDto(inventoryDto, inventory);
        
        // Ensure product ID consistency
        inventoryDto.setProductId(productId);
        
        // Set last updated timestamp
        inventory.setLastUpdated(LocalDateTime.now());
        
        // Save updated inventory
        Inventory updatedInventory = inventoryRepository.save(inventory);
        
        return inventoryMapper.toDto(updatedInventory);
    }

    /**
     * Reserve stock for a product if available
     * 
     * @param productId Product ID
     * @param quantity Quantity to reserve
     * @return true if reservation successful, false if insufficient stock
     * @throws IllegalArgumentException If quantity is invalid
     * @throws RuntimeException If inventory not found for the product
     */
    @Transactional
    public boolean reserveStock(Long productId, Integer quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity to reserve must be positive");
        }
        
        logger.debug("Attempting to reserve {} units for product ID: {}", quantity, productId);
        
        Inventory inventory = inventoryRepository.findByProductId(productId);
        if (inventory == null) {
            throw new RuntimeException("Inventory not found for product ID: " + productId);
        }
        
        // Check if enough stock is available
        if (inventory.getAvailableQuantity() < quantity) {
            logger.warn("Cannot reserve {} units for product ID: {}. Only {} units available.",
                    quantity, productId, inventory.getAvailableQuantity());
            return false;
        }
        
        // Reserve stock
        inventory.setReservedQuantity(inventory.getReservedQuantity() + quantity);
        inventory.setLastUpdated(LocalDateTime.now());
        inventoryRepository.save(inventory);
        
        logger.debug("Successfully reserved {} units for product ID: {}", quantity, productId);
        return true;
    }

    /**
     * Release previously reserved stock
     * 
     * @param productId Product ID
     * @param quantity Quantity to release
     * @throws IllegalArgumentException If quantity is invalid
     * @throws RuntimeException If inventory not found or reserved quantity is insufficient
     */
    @Transactional
    public void releaseStock(Long productId, Integer quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity to release must be positive");
        }
        
        logger.debug("Releasing {} reserved units for product ID: {}", quantity, productId);
        
        Inventory inventory = inventoryRepository.findByProductId(productId);
        if (inventory == null) {
            throw new RuntimeException("Inventory not found for product ID: " + productId);
        }
        
        // Verify we have enough reserved stock to release
        if (inventory.getReservedQuantity() < quantity) {
            throw new RuntimeException("Cannot release more than reserved quantity. " +
                    "Product ID: " + productId + 
                    ", Reserved: " + inventory.getReservedQuantity() + 
                    ", Requested to release: " + quantity);
        }
        
        // Release reserved stock
        inventory.setReservedQuantity(inventory.getReservedQuantity() - quantity);
        inventory.setLastUpdated(LocalDateTime.now());
        inventoryRepository.save(inventory);
        
        logger.debug("Successfully released {} units for product ID: {}", quantity, productId);
    }

    /**
     * Get products with stock levels below their reorder threshold
     * 
     * @return List of product DTOs with low stock
     */
    @Transactional(readOnly = true)
    public List<ProductDto> getLowStockProducts() {
        logger.debug("Retrieving products with low stock");
        
        // Replace with actual implementation when repository method is available
        List<Inventory> lowStockInventories = new ArrayList<>();
        
        // This is a temporary implementation until findLowStockProducts() is implemented
        List<Inventory> allInventory = inventoryRepository.findAll();
        for (Inventory inv : allInventory) {
            if (inv.getStockQuantity() <= inv.getReorderLevel()) {
                lowStockInventories.add(inv);
            }
        }
        
        List<ProductDto> lowStockProducts = new ArrayList<>();
        
        for (Inventory inventory : lowStockInventories) {
            ProductDto productDto = new ProductDto();
            
            // Map product data
            Product product = inventory.getProduct();
            if (product != null) {
                productDto.setId(product.getId());
                productDto.setSku(product.getSku());
                productDto.setName(product.getName());
            } else {
                productDto.setId(inventory.getProductId());
            }
            
            // Add stock information
            productDto.setStockQuantity(inventory.getStockQuantity());
            productDto.setAvailableQuantity(inventory.getAvailableQuantity());
            
            lowStockProducts.add(productDto);
        }
        
        return lowStockProducts;
    }

    /**
     * Check if sufficient stock is available for a specified quantity
     * 
     * @param productId Product ID
     * @param quantity Quantity needed
     * @return true if sufficient stock available, false otherwise
     * @throws RuntimeException If inventory not found for the product
     */
    @Transactional(readOnly = true)
    public boolean isStockAvailable(Long productId, Integer quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        
        logger.debug("Checking stock availability for {} units of product ID: {}", quantity, productId);
        
        Inventory inventory = inventoryRepository.findByProductId(productId);
        if (inventory == null) {
            throw new RuntimeException("Inventory not found for product ID: " + productId);
        }
        
        return inventory.getAvailableQuantity() >= quantity;
    }

    /**
     * Adjust stock level with a reason for tracking
     * 
     * @param productId Product ID
     * @param adjustment Amount to adjust (positive or negative)
     * @param reason Reason for adjustment
     * @throws RuntimeException If inventory not found for the product or resulting stock would be negative
     */
    @Transactional
    public void adjustStock(Long productId, Integer adjustment, String reason) {
        if (adjustment == 0) {
            return; // No change needed
        }
        
        logger.debug("Adjusting stock for product ID: {}, adjustment: {}, reason: {}", 
                productId, adjustment, reason);
        
        Inventory inventory = inventoryRepository.findByProductId(productId);
        if (inventory == null) {
            throw new RuntimeException("Inventory not found for product ID: " + productId);
        }
        
        Integer newStockLevel = inventory.getStockQuantity() + adjustment;
        
        // Validate new stock level
        if (newStockLevel < 0) {
            throw new RuntimeException("Stock adjustment would result in negative stock. " +
                    "Product ID: " + productId + 
                    ", Current stock: " + inventory.getStockQuantity() + 
                    ", Adjustment: " + adjustment);
        }
        
        // Update stock quantity
        inventory.setStockQuantity(newStockLevel);
        inventory.setLastUpdated(LocalDateTime.now());
        
        // TODO: Implement inventory history tracking for audit purposes
        // inventoryHistoryRepository.save(new InventoryHistory(inventory, adjustment, reason));
        
        inventoryRepository.save(inventory);
        
        // Check if stock is now below reorder level
        if (inventory.isReorderRequired()) {
            logger.warn("Product ID: {} is below reorder level after adjustment. Current stock: {}, Reorder level: {}", 
                    productId, newStockLevel, inventory.getReorderLevel());
            
            // TODO: Implement notification for low stock
        }
    }
    
    /**
     * Update a ProductDto with its current inventory information
     * 
     * @param productDto The ProductDto to update
     */
    @Transactional(readOnly = true)
    public void updateProductDtoWithInventoryData(ProductDto productDto) {
        if (productDto == null || productDto.getId() == null) {
            return;
        }
        
        try {
            Inventory inventory = inventoryRepository.findByProductId(productDto.getId());
            if (inventory != null) {
                productDto.setStockQuantity(inventory.getStockQuantity());
                productDto.setAvailableQuantity(inventory.getAvailableQuantity());
                productDto.setReservedQuantity(inventory.getReservedQuantity());
                productDto.setReorderLevel(inventory.getReorderLevel());
                productDto.setBackordered(inventory.getBackordered());
            }
        } catch (Exception e) {
            logger.error("Error updating product DTO with inventory data for product ID: {}", 
                    productDto.getId(), e);
        }
    }

    /**
     * Update product inventory with a new stock quantity
     * 
     * @param productId Product ID
     * @param stockQuantity New stock quantity
     * @return Updated inventory DTO
     */
    @Transactional
    public InventoryDto updateProductInventory(Long productId, Integer stockQuantity) {
        Inventory inventory = inventoryRepository.findByProductId(productId);
        
        if (inventory == null) {
            // Create new inventory record if it doesn't exist
            inventory = new Inventory();
            inventory.setProductId(productId);
            inventory.setStockQuantity(stockQuantity);
            inventory.setReservedQuantity(0);
            inventory.setReorderLevel(10); // Default reorder level
            inventory.setBackordered(false);
        } else {
            // Update existing inventory
            inventory.setStockQuantity(stockQuantity);
        }
        
        inventory.setLastUpdated(LocalDateTime.now());
        inventoryRepository.save(inventory);
        
        return inventoryMapper.toDto(inventory);
    }
    
    /**
     * Delete inventory record for a product
     * 
     * @param productId Product ID
     */
    @Transactional
    public void deleteInventoryForProduct(Long productId) {
        Inventory inventory = inventoryRepository.findByProductId(productId);
        if (inventory != null) {
            inventoryRepository.delete(inventory);
            logger.debug("Deleted inventory for product ID: {}", productId);
        }
    }
}