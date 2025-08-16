package com.gradlemedium207.productcatalog.mapper;

import com.gradlemedium207.productcatalog.model.Inventory;
import com.gradlemedium207.productcatalog.dto.InventoryDto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;
import java.util.stream.Collectors;

/**
 * Mapper for converting between Inventory entity and InventoryDto.
 * 
 * This class provides methods to convert Inventory entities to DTOs and vice versa,
 * as well as methods to handle collections of these objects. It implements a medium 
 * level of complexity by handling null checks and derived calculations.
 */
public class InventoryMapper {

    /**
     * Converts an Inventory entity to an InventoryDto
     *
     * @param inventory The inventory entity to convert
     * @return The corresponding InventoryDto, or null if input is null
     */
    public InventoryDto toDto(Inventory inventory) {
        if (inventory == null) {
            return null;
        }

        InventoryDto inventoryDto = new InventoryDto();
        
        inventoryDto.setId(inventory.getId());
        inventoryDto.setProductId(inventory.getProduct() != null ? inventory.getProduct().getId() : null);
        inventoryDto.setStockQuantity(inventory.getStockQuantity());
        inventoryDto.setReservedQuantity(inventory.getReservedQuantity());
        inventoryDto.setReorderLevel(inventory.getReorderLevel());
        inventoryDto.setMaxStockLevel(inventory.getMaxStockLevel());
        inventoryDto.setWarehouseLocation(inventory.getWarehouseLocation());
        
        // Available quantity is derived but we'll still set it for consistency
        inventoryDto.setAvailableQuantity(inventory.getAvailableQuantity());

        return inventoryDto;
    }

    /**
     * Converts an InventoryDto to an Inventory entity.
     * Note: This method does not set the Product reference - that must be done separately.
     *
     * @param inventoryDto The DTO to convert
     * @return The corresponding Inventory entity, or null if input is null
     */
    public Inventory toEntity(InventoryDto inventoryDto) {
        if (inventoryDto == null) {
            return null;
        }

        Inventory inventory = new Inventory();
        
        // Note: We don't set the ID when creating a new entity from a DTO
        // as this is typically handled by the persistence layer
        if (inventoryDto.getId() != null) {
            // FIXME: Setting IDs manually might conflict with persistence layer management
            // Consider removing this if using JPA's ID generation
            inventory.setId(inventoryDto.getId());
        }
        
        // Note: Product entity must be set separately as we only have the ID here
        inventory.setStockQuantity(inventoryDto.getStockQuantity() != null ? inventoryDto.getStockQuantity() : 0);
        inventory.setReservedQuantity(inventoryDto.getReservedQuantity() != null ? inventoryDto.getReservedQuantity() : 0);
        inventory.setReorderLevel(inventoryDto.getReorderLevel());
        inventory.setMaxStockLevel(inventoryDto.getMaxStockLevel());
        inventory.setWarehouseLocation(inventoryDto.getWarehouseLocation());
        inventory.setLastUpdated(LocalDateTime.now());
        
        return inventory;
    }

    /**
     * Converts a list of Inventory entities to a list of InventoryDtos
     *
     * @param inventories The list of inventory entities to convert
     * @return The corresponding list of InventoryDtos, or an empty list if input is null
     */
    public List<InventoryDto> toDtoList(List<Inventory> inventories) {
        if (inventories == null) {
            return new ArrayList<>();
        }
        
        return inventories.stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    /**
     * Updates an existing Inventory entity with data from an InventoryDto.
     * This method does not update the Product reference.
     *
     * @param inventoryDto The source DTO with updated data
     * @param inventory The target entity to update
     */
    public void updateEntityFromDto(InventoryDto inventoryDto, Inventory inventory) {
        if (inventoryDto == null || inventory == null) {
            // TODO: Consider throwing an IllegalArgumentException here
            return;
        }
        
        // Update all fields except product reference
        if (inventoryDto.getStockQuantity() != null) {
            inventory.setStockQuantity(inventoryDto.getStockQuantity());
        }
        
        if (inventoryDto.getReservedQuantity() != null) {
            inventory.setReservedQuantity(inventoryDto.getReservedQuantity());
        }
        
        if (inventoryDto.getReorderLevel() != null) {
            inventory.setReorderLevel(inventoryDto.getReorderLevel());
        }
        
        if (inventoryDto.getMaxStockLevel() != null) {
            inventory.setMaxStockLevel(inventoryDto.getMaxStockLevel());
        }
        
        inventory.setWarehouseLocation(inventoryDto.getWarehouseLocation());
        inventory.setLastUpdated(LocalDateTime.now());
    }
    
    /**
     * Creates a minimal InventoryDto with only essential data.
     * Useful for list views or summary displays.
     *
     * @param inventory The inventory entity to convert
     * @return A simplified DTO with basic inventory information
     */
    public InventoryDto toSummaryDto(Inventory inventory) {
        if (inventory == null) {
            return null;
        }
        
        InventoryDto summaryDto = new InventoryDto(
                inventory.getId(),
                inventory.getProduct() != null ? inventory.getProduct().getId() : null,
                inventory.getStockQuantity(),
                inventory.getReservedQuantity()
        );
        
        // Only include critical fields for summary
        summaryDto.setWarehouseLocation(inventory.getWarehouseLocation());
        
        return summaryDto;
    }
    
    /**
     * Converts a list of Inventory entities to a list of summary InventoryDtos
     *
     * @param inventories The list of inventory entities to convert
     * @return The corresponding list of summary InventoryDtos
     */
    public List<InventoryDto> toSummaryDtoList(List<Inventory> inventories) {
        if (inventories == null) {
            return new ArrayList<>();
        }
        
        return inventories.stream()
                .map(this::toSummaryDto)
                .collect(Collectors.toList());
    }
}