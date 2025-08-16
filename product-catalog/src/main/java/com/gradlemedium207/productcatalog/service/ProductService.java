package com.gradlemedium207.productcatalog.service;

import com.gradlemedium207.productcatalog.dto.ProductDto;
import com.gradlemedium207.productcatalog.dto.InventoryDto;
import com.gradlemedium207.productcatalog.mapper.ProductMapper;
import com.gradlemedium207.productcatalog.model.Product;
import com.gradlemedium207.productcatalog.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Core service for product management operations including CRUD and business logic.
 * This service handles all product-related operations and coordinates with other services
 * like CategoryService and InventoryService to manage the complete product lifecycle.
 */
@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;
    private final CategoryService categoryService;
    private final InventoryService inventoryService;

    /**
     * Constructor with required dependencies
     *
     * @param productRepository Product repository for data access
     * @param productMapper Mapper for converting between entities and DTOs
     * @param categoryService Service for category management
     * @param inventoryService Service for inventory management
     */
    @Autowired
    public ProductService(
            ProductRepository productRepository,
            ProductMapper productMapper,
            CategoryService categoryService,
            InventoryService inventoryService) {
        this.productRepository = productRepository;
        this.productMapper = productMapper;
        this.categoryService = categoryService;
        this.inventoryService = inventoryService;
    }

    /**
     * Get all products with pagination
     *
     * @param page Page number (0-based)
     * @param size Number of items per page
     * @return List of product DTOs
     */
    public List<ProductDto> getAllProducts(int page, int size) {
        Pageable pageable = new PageRequest(page, size);
        Page<Product> productPage = productRepository.findAll(pageable);
        
        List<ProductDto> productDtos = productPage.getContent().stream()
                .map(productMapper::toDto)
                .collect(Collectors.toList());
        
        // Fetch and set inventory information for each product
        productDtos.forEach(productDto -> {
            try {
                inventoryService.updateProductDtoWithInventoryData(productDto);
            } catch (Exception e) {
                // FIXME: Improve error handling for inventory data retrieval
                // Log error but don't fail the entire request
                System.err.println("Error fetching inventory for product ID: " + productDto.getId());
            }
        });
        
        return productDtos;
    }

    /**
     * Get product by ID
     *
     * @param id Product ID
     * @return ProductDto if found, null otherwise
     */
    public ProductDto getProductById(Long id) {
        if (id == null) {
            return null;
        }
        
        Product product = productRepository.findOne(id);
        if (product == null) {
            return null;
        }
        
        ProductDto productDto = productMapper.toDto(product);
        // Update with inventory information
        inventoryService.updateProductDtoWithInventoryData(productDto);
        return productDto;
    }

    /**
     * Create a new product
     *
     * @param productDto Product data to create
     * @return Created product DTO with ID
     */
    @Transactional
    public ProductDto createProduct(ProductDto productDto) {
        // Validate product data before creating
        if (!validateProduct(productDto)) {
            // TODO: Replace with proper exception handling
            throw new IllegalArgumentException("Invalid product data");
        }
        
        // Check if SKU is unique
        if (!isSkuUnique(productDto.getSku(), null)) {
            // TODO: Create custom exception for this case
            throw new IllegalArgumentException("Product SKU already exists: " + productDto.getSku());
        }

        // Convert DTO to entity
        Product product = productMapper.toEntity(productDto);
        
        // Save the product
        Product savedProduct = productRepository.save(product);
        
        // Convert back to DTO
        ProductDto savedProductDto = productMapper.toDto(savedProduct);
        
        // If inventory data is present, update inventory
        if (productDto.getStockQuantity() != null) {
            inventoryService.updateProductInventory(savedProduct.getId(), productDto.getStockQuantity());
            savedProductDto.setStockQuantity(productDto.getStockQuantity());
            savedProductDto.setAvailableQuantity(productDto.getStockQuantity());
        }
        
        return savedProductDto;
    }

    /**
     * Update an existing product
     *
     * @param id Product ID
     * @param productDto Updated product data
     * @return Updated product DTO
     */
    @Transactional
    public ProductDto updateProduct(Long id, ProductDto productDto) {
        if (id == null || productDto == null) {
            // TODO: Replace with proper exception
            throw new IllegalArgumentException("Product ID and data cannot be null");
        }
        
        // Check if product exists
        Product existingProduct = productRepository.findOne(id);
        if (existingProduct == null) {
            throw new IllegalArgumentException("Product not found with ID: " + id);
        }
        
        // Validate product data
        if (!validateProduct(productDto)) {
            throw new IllegalArgumentException("Invalid product data");
        }
        
        // Check if SKU is unique (if changed)
        if (productDto.getSku() != null && 
                !existingProduct.getSku().equals(productDto.getSku()) && 
                !isSkuUnique(productDto.getSku(), id)) {
            throw new IllegalArgumentException("Product SKU already exists: " + productDto.getSku());
        }
        
        // Set ID to ensure we're updating the right entity
        productDto.setId(id);
        
        // Update entity fields from DTO
        // We don't directly convert to entity to preserve any fields not in the DTO
        updateProductFromDto(existingProduct, productDto);
        
        // Save updated product
        Product updatedProduct = productRepository.save(existingProduct);
        
        // Update inventory if stock quantity is provided
        Integer stockQuantity = productDto.getStockQuantity();
        if (stockQuantity != null) {
            inventoryService.updateProductInventory(id, stockQuantity);
        }
        
        // Convert back to DTO with updated inventory data
        ProductDto resultDto = productMapper.toDto(updatedProduct);
        inventoryService.updateProductDtoWithInventoryData(resultDto);
        
        return resultDto;
    }

    /**
     * Delete a product by ID
     *
     * @param id Product ID to delete
     */
    @Transactional
    public void deleteProduct(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Product ID cannot be null");
        }
        
        // Check if product exists
        if (!productRepository.exists(id)) {
            throw new IllegalArgumentException("Product not found with ID: " + id);
        }
        
        // Delete related inventory records first
        // This should cascade in the database, but we'll handle it explicitly
        try {
            inventoryService.deleteInventoryForProduct(id);
        } catch (Exception e) {
            // Log the error but continue with product deletion
            System.err.println("Error deleting inventory for product ID: " + id);
        }
        
        // Delete the product
        productRepository.delete(id);
    }

    /**
     * Get products by category ID
     *
     * @param categoryId Category ID
     * @return List of product DTOs in the category
     */
    public List<ProductDto> getProductsByCategory(Long categoryId) {
        if (categoryId == null) {
            throw new IllegalArgumentException("Category ID cannot be null");
        }
        
        // Verify category exists
        if (!categoryService.categoryExists(categoryId)) {
            throw new IllegalArgumentException("Category not found with ID: " + categoryId);
        }
        
        List<Product> products = productRepository.findByCategoryId(categoryId);
        
        // Convert to DTOs and include inventory information
        return products.stream()
                .map(product -> {
                    ProductDto dto = productMapper.toDto(product);
                    inventoryService.updateProductDtoWithInventoryData(dto);
                    return dto;
                })
                .collect(Collectors.toList());
    }

    /**
     * Get inventory information for a specific product by ID
     * This is a convenience method that delegates to InventoryService
     * 
     * @param productId Product ID to lookup
     * @return Inventory DTO with stock information
     */
    public InventoryDto getInventoryByProductId(Long productId) {
        return inventoryService.getInventoryByProductId(productId);
    }
    
    /**
     * Reserve product inventory
     * This is a convenience method that delegates to InventoryService
     * 
     * @param productId Product ID
     * @param quantity Quantity to reserve
     * @return true if reservation successful, false if insufficient stock
     */
    @Transactional
    public boolean reserveProductInventory(Long productId, Integer quantity) {
        return inventoryService.reserveStock(productId, quantity);
    }
    
    /**
     * Release previously reserved product inventory
     * This is a convenience method that delegates to InventoryService
     * 
     * @param productId Product ID
     * @param quantity Quantity to release
     */
    @Transactional
    public void releaseProductInventory(Long productId, Integer quantity) {
        inventoryService.releaseStock(productId, quantity);
    }
    public boolean validateProduct(ProductDto productDto) {
        if (productDto == null) {
            return false;
        }
        
        // Validate required fields
        if (productDto.getSku() == null || productDto.getSku().trim().isEmpty()) {
            return false;
        }
        
        if (productDto.getName() == null || productDto.getName().trim().isEmpty()) {
            return false;
        }
        
        if (productDto.getPrice() == null || productDto.getPrice().doubleValue() < 0) {
            return false;
        }
        
        // If category is specified, validate it
        if (productDto.getCategory() != null && productDto.getCategory().getId() != null) {
            if (!categoryService.categoryExists(productDto.getCategory().getId())) {
                return false;
            }
        }
        
        return true;
    }

    /**
     * Check if product SKU is unique
     *
     * @param sku SKU to check
     * @param productId Product ID to exclude from check (for updates)
     * @return true if SKU is unique, false otherwise
     */
    public boolean isSkuUnique(String sku, Long productId) {
        if (sku == null || sku.trim().isEmpty()) {
            return false;
        }
        
        // Find product with the same SKU
        Product productWithSku = productRepository.findBySku(sku);
        
        // If no product found with this SKU, it's unique
        if (productWithSku == null) {
            return true;
        }
        
        // For updates: if the found product is the same as the one being updated, SKU is still unique
        return productId != null && Objects.equals(productWithSku.getId(), productId);
    }

    /**
     * Update product entity fields from DTO
     *
     * @param product Product entity to update
     * @param productDto DTO containing updated fields
     */
    private void updateProductFromDto(Product product, ProductDto productDto) {
        // Update only non-null fields from DTO
        if (productDto.getSku() != null) {
            product.setSku(productDto.getSku());
        }
        
        if (productDto.getName() != null) {
            product.setName(productDto.getName());
        }
        
        if (productDto.getDescription() != null) {
            product.setDescription(productDto.getDescription());
        }
        
        if (productDto.getPrice() != null) {
            product.setPrice(productDto.getPrice());
        }
        
        if (productDto.getImageUrl() != null) {
            product.setImageUrl(productDto.getImageUrl());
        }
        
        if (productDto.getActive() != null) {
            product.setActive(productDto.getActive());
        }
        
        // Handle category update if provided
        if (productDto.getCategory() != null && productDto.getCategory().getId() != null) {
            // Set the category reference
            product.setCategory(categoryService.getCategoryEntityById(productDto.getCategory().getId()));
        }
        
        // NOTE: Product attributes would typically be handled here,
        // but that's a more complex operation that might warrant its own method
        // TODO: Implement attribute update logic
    }
}