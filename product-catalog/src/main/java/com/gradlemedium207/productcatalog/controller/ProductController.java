package com.gradlemedium207.productcatalog.controller;

import com.gradlemedium207.productcatalog.service.ProductService;
import com.gradlemedium207.productcatalog.dto.ProductDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for product management operations
 * Provides endpoints for CRUD operations on products and category-based product retrieval
 */
@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    /**
     * Constructor injection for dependencies
     * 
     * @param productService Product service dependency
     */
    @Autowired
    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    /**
     * Get all products with pagination
     * 
     * @param page Page number (0-based)
     * @param size Number of items per page
     * @return List of product DTOs with HTTP status
     */
    @GetMapping
    public ResponseEntity<List<ProductDto>> getAllProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        List<ProductDto> products = productService.getAllProducts(page, size);
        return new ResponseEntity<>(products, HttpStatus.OK);
    }

    /**
     * Get product by ID
     * 
     * @param id Product ID
     * @return Product DTO with HTTP status or 404 if not found
     */
    @GetMapping("/{id}")
    public ResponseEntity<ProductDto> getProductById(@PathVariable Long id) {
        try {
            ProductDto productDto = productService.getProductById(id);
            return new ResponseEntity<>(productDto, HttpStatus.OK);
        } catch (Exception e) {
            // If product not found, return 404 Not Found
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    /**
     * Create a new product
     * 
     * @param productDto Product data transfer object
     * @return Created product with HTTP status
     */
    @PostMapping
    public ResponseEntity<ProductDto> createProduct(@RequestBody ProductDto productDto) {
        // Validate product data
        if (!productService.validateProduct(productDto)) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
        
        // Create product and return with 201 Created status
        ProductDto createdProduct = productService.createProduct(productDto);
        return new ResponseEntity<>(createdProduct, HttpStatus.CREATED);
    }

    /**
     * Update an existing product
     * 
     * @param id Product ID to update
     * @param productDto Updated product data
     * @return Updated product with HTTP status
     */
    @PutMapping("/{id}")
    public ResponseEntity<ProductDto> updateProduct(
            @PathVariable Long id,
            @RequestBody ProductDto productDto) {
        
        try {
            // Check if product exists
            ProductDto existingProduct = productService.getProductById(id);
            
            // Update product with new data
            // Set the ID to ensure we're updating the correct product
            productDto.setId(id);
            ProductDto updatedProduct = productService.updateProduct(id, productDto);
            
            return new ResponseEntity<>(updatedProduct, HttpStatus.OK);
        } catch (Exception e) {
            // If product not found, return 404 Not Found
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    /**
     * Delete a product
     * 
     * @param id Product ID to delete
     * @return Empty response with HTTP status
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        try {
            // Check if product exists before deleting
            ProductDto existingProduct = productService.getProductById(id);
            
            // Delete product
            productService.deleteProduct(id);
            
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } catch (Exception e) {
            // If product not found, return 404 Not Found
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    /**
     * Get products by category
     * 
     * @param categoryId Category ID
     * @return List of products in the category with HTTP status
     */
    @GetMapping("/category/{categoryId}")
    public ResponseEntity<List<ProductDto>> getProductsByCategory(@PathVariable Long categoryId) {
        List<ProductDto> products = productService.getProductsByCategory(categoryId);
        
        // Return empty list instead of 404 if no products found for category
        return new ResponseEntity<>(products, HttpStatus.OK);
    }
}