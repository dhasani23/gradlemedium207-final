package com.gradlemedium207.productcatalog.dto;

/**
 * Data transfer object for inventory information.
 * This class represents inventory details for a product in the catalog,
 * including stock levels, warehouse locations, and reorder thresholds.
 */
public class InventoryDto {

    private Long id;
    private Long productId;
    private Integer stockQuantity;
    private Integer reservedQuantity;
    private Integer reorderLevel;
    private Integer maxStockLevel;
    private String warehouseLocation;
    private Integer availableQuantity;

    /**
     * Default constructor
     */
    public InventoryDto() {
        // Default constructor required for Jackson JSON processing
    }

    /**
     * Constructor with essential inventory fields
     *
     * @param id The inventory ID
     * @param productId The associated product ID
     * @param stockQuantity The current stock quantity
     * @param reservedQuantity The reserved stock quantity
     */
    public InventoryDto(Long id, Long productId, Integer stockQuantity, Integer reservedQuantity) {
        this.id = id;
        this.productId = productId;
        this.stockQuantity = stockQuantity;
        this.reservedQuantity = reservedQuantity;
        this.availableQuantity = calculateAvailableQuantity();
    }

    /**
     * Get inventory ID
     *
     * @return The inventory ID
     */
    public Long getId() {
        return id;
    }

    /**
     * Set inventory ID
     *
     * @param id The inventory ID
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Get associated product ID
     *
     * @return The product ID
     */
    public Long getProductId() {
        return productId;
    }

    /**
     * Set associated product ID
     *
     * @param productId The product ID
     */
    public void setProductId(Long productId) {
        this.productId = productId;
    }

    /**
     * Get current stock quantity
     *
     * @return The stock quantity
     */
    public Integer getStockQuantity() {
        return stockQuantity;
    }

    /**
     * Set stock quantity and recalculate available quantity
     *
     * @param stockQuantity The stock quantity
     */
    public void setStockQuantity(Integer stockQuantity) {
        this.stockQuantity = stockQuantity;
        this.availableQuantity = calculateAvailableQuantity();
    }

    /**
     * Get reserved stock quantity
     *
     * @return The reserved quantity
     */
    public Integer getReservedQuantity() {
        return reservedQuantity;
    }

    /**
     * Set reserved quantity and recalculate available quantity
     *
     * @param reservedQuantity The reserved quantity
     */
    public void setReservedQuantity(Integer reservedQuantity) {
        this.reservedQuantity = reservedQuantity;
        this.availableQuantity = calculateAvailableQuantity();
    }

    /**
     * Get reorder level threshold
     *
     * @return The reorder level
     */
    public Integer getReorderLevel() {
        return reorderLevel;
    }

    /**
     * Set reorder level threshold
     *
     * @param reorderLevel The reorder level
     */
    public void setReorderLevel(Integer reorderLevel) {
        this.reorderLevel = reorderLevel;
    }

    /**
     * Get maximum stock level
     *
     * @return The maximum stock level
     */
    public Integer getMaxStockLevel() {
        return maxStockLevel;
    }

    /**
     * Set maximum stock level
     *
     * @param maxStockLevel The maximum stock level
     */
    public void setMaxStockLevel(Integer maxStockLevel) {
        this.maxStockLevel = maxStockLevel;
    }

    /**
     * Get warehouse location
     *
     * @return The warehouse location
     */
    public String getWarehouseLocation() {
        return warehouseLocation;
    }

    /**
     * Set warehouse location
     *
     * @param warehouseLocation The warehouse location
     */
    public void setWarehouseLocation(String warehouseLocation) {
        this.warehouseLocation = warehouseLocation;
    }

    /**
     * Get available quantity (stock - reserved)
     *
     * @return The available quantity
     */
    public Integer getAvailableQuantity() {
        return availableQuantity;
    }

    /**
     * Set available quantity
     * 
     * @param availableQuantity The available quantity
     */
    public void setAvailableQuantity(Integer availableQuantity) {
        this.availableQuantity = availableQuantity;
    }

    /**
     * Calculate the available quantity as stock quantity minus reserved quantity
     *
     * @return The calculated available quantity
     */
    private Integer calculateAvailableQuantity() {
        if (stockQuantity == null || reservedQuantity == null) {
            return null;
        }
        return Math.max(0, stockQuantity - reservedQuantity);
    }

    /**
     * Check if stock is below reorder level and needs replenishment
     * 
     * @return True if stock needs to be reordered, false otherwise
     */
    public boolean needsReorder() {
        if (stockQuantity == null || reorderLevel == null) {
            return false;
        }
        return stockQuantity <= reorderLevel;
    }

    /**
     * Check if adding the given quantity would exceed max stock level
     *
     * @param quantityToAdd The quantity to add
     * @return True if adding would exceed max level, false otherwise
     */
    /**
     * Check if there's sufficient stock available for the requested quantity
     * 
     * @param quantity The requested quantity
     * @return True if sufficient stock is available, false otherwise
     */
    public boolean isStockAvailable(int quantity) {
        if (availableQuantity == null || quantity <= 0) {
            return false;
        }
        return availableQuantity >= quantity;
    }
    public boolean wouldExceedMaxLevel(Integer quantityToAdd) {
        if (stockQuantity == null || maxStockLevel == null || quantityToAdd == null) {
            return false;
        }
        return (stockQuantity + quantityToAdd) > maxStockLevel;
    }

    @Override
    public String toString() {
        return "InventoryDto{" +
                "id=" + id +
                ", productId=" + productId +
                ", stockQuantity=" + stockQuantity +
                ", reservedQuantity=" + reservedQuantity +
                ", reorderLevel=" + reorderLevel +
                ", maxStockLevel=" + maxStockLevel +
                ", warehouseLocation='" + warehouseLocation + '\'' +
                ", availableQuantity=" + availableQuantity +
                '}';
    }
}