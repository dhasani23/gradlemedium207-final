package com.gradlemedium207.productcatalog.model;

import com.gradlemedium207.common.entity.BaseEntity;

import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * Entity for tracking product inventory levels and stock management.
 * 
 * This class manages product inventory information including current stock levels,
 * reserved quantities, reorder thresholds, and warehouse location details.
 * It extends BaseEntity to inherit common fields like id, createdDate, updatedDate,
 * version, createdBy, and updatedBy.
 */
@Entity
@Table(name = "inventory")
public class Inventory extends BaseEntity {

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "product_id", nullable = false, unique = true)
    private Product product;
    
    @Column(name = "product_id", insertable = false, updatable = false)
    private Long productId;

    @Column(name = "stock_quantity", nullable = false)
    private Integer stockQuantity;

    @Column(name = "reserved_quantity", nullable = false)
    private Integer reservedQuantity;

    @Column(name = "reorder_level")
    private Integer reorderLevel;

    @Column(name = "max_stock_level")
    private Integer maxStockLevel;

    @Column(name = "warehouse_location")
    private String warehouseLocation;

    @Column(name = "last_updated")
    private LocalDateTime lastUpdated;
    
    @Column(name = "backordered")
    private Boolean backordered = false;

    /**
     * Default constructor for JPA
     */
    public Inventory() {
        // Default constructor required by JPA
        this.stockQuantity = 0;
        this.reservedQuantity = 0;
    }

    /**
     * Constructor with essential inventory fields
     * 
     * @param product Associated product
     * @param stockQuantity Current stock quantity
     */
    public Inventory(Product product, Integer stockQuantity) {
        this.product = product;
        this.stockQuantity = stockQuantity;
        this.reservedQuantity = 0;
        this.lastUpdated = LocalDateTime.now();
    }

    /**
     * Get inventory ID
     * 
     * @return The inventory ID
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
     * @param product The product to associate
     */
    public void setProduct(Product product) {
        this.product = product;
    }
    
    /**
     * Get the product ID (for use when product isn't loaded)
     * 
     * @return The product ID
     */
    public Long getProductId() {
        if (productId != null) {
            return productId;
        }
        return product != null ? product.getId() : null;
    }
    
    /**
     * Set the product ID
     * 
     * @param productId The product ID to set
     */
    public void setProductId(Long productId) {
        this.productId = productId;
    }

    /**
     * Get current stock quantity
     * 
     * @return The current stock quantity
     */
    public Integer getStockQuantity() {
        return stockQuantity;
    }

    /**
     * Set stock quantity
     * 
     * @param stockQuantity The stock quantity to set
     */
    public void setStockQuantity(Integer stockQuantity) {
        if (stockQuantity < 0) {
            // FIXME: Should throw a proper validation exception instead of IllegalArgumentException
            throw new IllegalArgumentException("Stock quantity cannot be negative");
        }
        this.stockQuantity = stockQuantity;
        this.lastUpdated = LocalDateTime.now();
    }

    /**
     * Get reserved quantity
     * 
     * @return The reserved quantity
     */
    public Integer getReservedQuantity() {
        return reservedQuantity;
    }

    /**
     * Set reserved quantity
     * 
     * @param reservedQuantity The reserved quantity to set
     */
    public void setReservedQuantity(Integer reservedQuantity) {
        if (reservedQuantity < 0) {
            throw new IllegalArgumentException("Reserved quantity cannot be negative");
        }
        this.reservedQuantity = reservedQuantity;
        this.lastUpdated = LocalDateTime.now();
    }

    /**
     * Get available quantity (stock - reserved)
     * 
     * @return The available quantity
     */
    public Integer getAvailableQuantity() {
        return stockQuantity - reservedQuantity;
    }

    /**
     * Get reorder level threshold
     * 
     * @return The reorder level threshold
     */
    public Integer getReorderLevel() {
        return reorderLevel;
    }

    /**
     * Set reorder level threshold
     * 
     * @param reorderLevel The reorder level to set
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
     * @param maxStockLevel The maximum stock level to set
     */
    public void setMaxStockLevel(Integer maxStockLevel) {
        if (maxStockLevel != null && reorderLevel != null && maxStockLevel < reorderLevel) {
            // TODO: Consider implementing a proper validation system
            throw new IllegalArgumentException("Maximum stock level cannot be less than reorder level");
        }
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
     * @param warehouseLocation The warehouse location to set
     */
    public void setWarehouseLocation(String warehouseLocation) {
        this.warehouseLocation = warehouseLocation;
    }

    /**
     * Get last inventory update timestamp
     * 
     * @return The last updated timestamp
     */
    public LocalDateTime getLastUpdated() {
        return lastUpdated;
    }

    /**
     * Set last inventory update timestamp
     * 
     * @param lastUpdated The last updated timestamp to set
     */
    public void setLastUpdated(LocalDateTime lastUpdated) {
        this.lastUpdated = lastUpdated;
    }
    
    /**
     * Check if product is backordered
     * 
     * @return True if backordered, false otherwise
     */
    public Boolean getBackordered() {
        return backordered;
    }

    /**
     * Set product backordered status
     * 
     * @param backordered The backordered status to set
     */
    public void setBackordered(Boolean backordered) {
        this.backordered = backordered;
    }

    /**
     * Reserve stock if available
     * 
     * @param quantity Quantity to reserve
     * @return true if reservation was successful, false otherwise
     */
    public boolean reserveStock(Integer quantity) {
        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException("Quantity to reserve must be positive");
        }
        
        Integer availableQty = getAvailableQuantity();
        if (availableQty >= quantity) {
            reservedQuantity += quantity;
            lastUpdated = LocalDateTime.now();
            return true;
        }
        
        return false;
    }

    /**
     * Release reserved stock
     * 
     * @param quantity Quantity to release from reservation
     */
    public void releaseReservedStock(Integer quantity) {
        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException("Quantity to release must be positive");
        }
        
        if (quantity > reservedQuantity) {
            // FIXME: Should create a specific exception for inventory operations
            throw new IllegalArgumentException("Cannot release more than reserved quantity");
        }
        
        reservedQuantity -= quantity;
        lastUpdated = LocalDateTime.now();
    }

    /**
     * Check if reorder is required based on current stock level and reorder threshold
     * 
     * @return true if reorder is required, false otherwise
     */
    public boolean isReorderRequired() {
        if (reorderLevel == null) {
            return false;
        }
        
        return stockQuantity <= reorderLevel;
    }
    
    /**
     * Updates stock level after a product sale
     * 
     * @param soldQuantity Quantity sold
     * @return true if update successful, false if insufficient stock
     */
    public boolean updateStockAfterSale(Integer soldQuantity) {
        if (soldQuantity == null || soldQuantity <= 0) {
            throw new IllegalArgumentException("Sold quantity must be positive");
        }
        
        // Check if we have enough reserved stock
        if (reservedQuantity < soldQuantity) {
            // TODO: Implement logging for inventory inconsistencies
            return false;
        }
        
        stockQuantity -= soldQuantity;
        reservedQuantity -= soldQuantity;
        lastUpdated = LocalDateTime.now();
        
        return true;
    }

    /**
     * Add stock to inventory (e.g., when receiving new products)
     * 
     * @param quantity Quantity to add
     */
    public void addStock(Integer quantity) {
        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException("Quantity to add must be positive");
        }
        
        stockQuantity += quantity;
        lastUpdated = LocalDateTime.now();
        
        // Check if we've exceeded maximum stock level
        if (maxStockLevel != null && stockQuantity > maxStockLevel) {
            // TODO: Generate alert for exceeding maximum stock level
        }
    }

    @Override
    public String toString() {
        return "Inventory{" +
                "id=" + getId() +
                ", product=" + (product != null ? product.getSku() : "null") +
                ", stockQuantity=" + stockQuantity +
                ", reservedQuantity=" + reservedQuantity +
                ", availableQuantity=" + getAvailableQuantity() +
                ", reorderLevel=" + reorderLevel +
                ", warehouseLocation='" + warehouseLocation + '\'' +
                ", lastUpdated=" + lastUpdated +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        
        Inventory inventory = (Inventory) o;
        
        // Use product for equality if available
        if (product != null && inventory.product != null) {
            return product.equals(inventory.product);
        }
        
        // Fall back to ID comparison
        return getId() != null && getId().equals(inventory.getId());
    }

    @Override
    public int hashCode() {
        // Use product for hash code if available
        if (product != null) {
            return product.hashCode();
        }
        
        // Fall back to ID for hash code
        return getId() != null ? getId().hashCode() : super.hashCode();
    }
}