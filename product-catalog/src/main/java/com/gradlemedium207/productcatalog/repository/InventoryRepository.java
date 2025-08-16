package com.gradlemedium207.productcatalog.repository;

import com.gradlemedium207.productcatalog.model.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * JPA repository for inventory data access operations.
 * 
 * This repository provides methods for querying and managing inventory records,
 * including finding inventory by product, locating items that need restocking,
 * and searching inventory by warehouse location.
 */
@Repository
public interface InventoryRepository extends JpaRepository<Inventory, Long> {

    /**
     * Find inventory record by product ID
     * 
     * @param productId The product ID to search for
     * @return The inventory record associated with the product ID
     */
    Inventory findByProductId(Long productId);
    
    /**
     * Find inventories with stock quantity less than the specified amount
     * Used for low stock reports and alerts
     * 
     * @param quantity The threshold quantity to compare against
     * @return List of inventory records with stock below the threshold
     */
    List<Inventory> findByStockQuantityLessThan(Integer quantity);
    
    /**
     * Find inventories with stock quantity less than or equal to the specified amount
     * Used for including items exactly at the threshold level
     * 
     * @param quantity The threshold quantity to compare against
     * @return List of inventory records with stock at or below the threshold
     */
    List<Inventory> findByStockQuantityLessThanEqual(Integer quantity);
    
    /**
     * Find inventories by warehouse location
     * Used for warehouse-specific inventory management and reporting
     * 
     * @param location The warehouse location to search for
     * @return List of inventory records at the specified warehouse location
     */
    List<Inventory> findByWarehouseLocation(String location);
    
    /**
     * Find inventories that need reordering (stock below reorder level)
     * This query identifies items where the current stock quantity is less than 
     * or equal to the defined reorder level
     * 
     * @return List of inventory records that need to be reordered
     */
    @Query("SELECT i FROM Inventory i WHERE i.stockQuantity <= i.reorderLevel AND i.reorderLevel IS NOT NULL")
    List<Inventory> findByReorderLevelGreaterThanStockQuantity();
    
    // TODO: Add method to find inventories with reserved quantity greater than a threshold
    
    /**
     * Find inventories by product SKU
     * Useful for looking up inventory when product ID is not available
     * 
     * @param sku The product SKU to search for
     * @return Inventory record associated with the product SKU
     */
    @Query("SELECT i FROM Inventory i JOIN i.product p WHERE p.sku = ?1")
    Inventory findByProductSku(String sku);
    
    /**
     * Find inventories with zero stock
     * Used for out-of-stock reporting
     * 
     * @return List of inventory records with zero stock
     */
    List<Inventory> findByStockQuantityEquals(Integer quantity);
    
    /**
     * Find inventories with specific reorder level
     * 
     * @param reorderLevel The reorder level to search for
     * @return List of inventory records with the specified reorder level
     */
    List<Inventory> findByReorderLevel(Integer reorderLevel);
    
    /**
     * FIXME: Performance optimization needed for large warehouse locations
     * Consider adding pagination or filtering capabilities
     */
}