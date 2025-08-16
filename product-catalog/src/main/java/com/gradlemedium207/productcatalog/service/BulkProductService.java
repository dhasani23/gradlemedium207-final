package com.gradlemedium207.productcatalog.service;

import com.gradlemedium207.productcatalog.dto.ProductDto;
import com.gradlemedium207.productcatalog.util.CsvUtils;
import com.gradlemedium207.productcatalog.util.ExcelUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * Service for bulk product operations like import, export, and batch updates.
 * This service provides functionality for processing multiple products at once,
 * including importing from and exporting to various file formats.
 */
@Service
public class BulkProductService {

    private final ProductService productService;
    private final CsvUtils csvUtils;
    private final ExcelUtils excelUtils;

    /**
     * Constructor with required dependencies
     *
     * @param productService Product service dependency
     * @param csvUtils CSV utility dependency
     * @param excelUtils Excel utility dependency
     */
    @Autowired
    public BulkProductService(ProductService productService, CsvUtils csvUtils, ExcelUtils excelUtils) {
        this.productService = productService;
        this.csvUtils = csvUtils;
        this.excelUtils = excelUtils;
    }

    /**
     * Import products from CSV file
     *
     * @param csvFile CSV file containing product data
     * @return List of imported products as DTOs
     */
    @Transactional
    public List<ProductDto> importProductsFromCsv(MultipartFile csvFile) {
        try {
            // Parse CSV file to get product DTOs
            List<ProductDto> productsToImport = csvUtils.parseProductsCsv(csvFile);
            
            // Validate products before import
            List<String> validationErrors = validateBulkImport(productsToImport);
            if (!validationErrors.isEmpty()) {
                // TODO: Create a custom exception for validation errors
                throw new IllegalArgumentException("Product import validation failed: " + String.join(", ", validationErrors));
            }
            
            // Process and save each product
            return processProductImport(productsToImport);
            
        } catch (IOException e) {
            // FIXME: Use a proper logging framework instead of System.err
            System.err.println("Error importing products from CSV: " + e.getMessage());
            throw new RuntimeException("Failed to import products from CSV", e);
        }
    }

    /**
     * Import products from Excel file
     *
     * @param excelFile Excel file containing product data
     * @return List of imported products as DTOs
     */
    @Transactional
    public List<ProductDto> importProductsFromExcel(MultipartFile excelFile) {
        try {
            // Parse Excel file to get product DTOs
            List<ProductDto> productsToImport = excelUtils.parseProductsExcel(excelFile);
            
            // Validate products before import
            List<String> validationErrors = validateBulkImport(productsToImport);
            if (!validationErrors.isEmpty()) {
                // TODO: Create a custom exception for validation errors
                throw new IllegalArgumentException("Product import validation failed: " + String.join(", ", validationErrors));
            }
            
            // Process and save each product
            return processProductImport(productsToImport);
            
        } catch (IOException e) {
            // FIXME: Use a proper logging framework instead of System.err
            System.err.println("Error importing products from Excel: " + e.getMessage());
            throw new RuntimeException("Failed to import products from Excel", e);
        }
    }

    /**
     * Export products to CSV format
     *
     * @param productIds List of product IDs to export (empty list means all products)
     * @return CSV content as byte array
     */
    public byte[] exportProductsToCsv(List<Long> productIds) {
        try {
            List<ProductDto> productsToExport = fetchProductsForExport(productIds);
            
            if (productsToExport.isEmpty()) {
                // Return empty CSV with just headers
                return csvUtils.convertProductsToCsv(new ArrayList<>());
            }
            
            // Convert products to CSV format
            return csvUtils.convertProductsToCsv(productsToExport);
            
        } catch (Exception e) {
            // FIXME: Use a proper logging framework
            System.err.println("Error exporting products to CSV: " + e.getMessage());
            throw new RuntimeException("Failed to export products to CSV", e);
        }
    }

    /**
     * Export products to Excel format
     *
     * @param productIds List of product IDs to export (empty list means all products)
     * @return Excel content as byte array
     */
    public byte[] exportProductsToExcel(List<Long> productIds) {
        try {
            List<ProductDto> productsToExport = fetchProductsForExport(productIds);
            
            // Convert products to Excel format
            return excelUtils.convertProductsToExcel(productsToExport);
            
        } catch (Exception e) {
            // FIXME: Use a proper logging framework
            System.err.println("Error exporting products to Excel: " + e.getMessage());
            throw new RuntimeException("Failed to export products to Excel", e);
        }
    }

    /**
     * Bulk update products
     *
     * @param productUpdates List of product updates
     * @return List of updated products as DTOs
     */
    @Transactional
    public List<ProductDto> bulkUpdateProducts(List<ProductDto> productUpdates) {
        List<ProductDto> updatedProducts = new ArrayList<>();
        List<String> errors = new ArrayList<>();
        AtomicInteger processedCount = new AtomicInteger(0);
        
        // Process each product update
        productUpdates.forEach(productDto -> {
            try {
                // Skip products without ID
                if (productDto.getId() == null) {
                    errors.add("Product update missing ID at index " + processedCount.get());
                } else {
                    // Update the product
                    ProductDto updatedProduct = productService.updateProduct(productDto.getId(), productDto);
                    updatedProducts.add(updatedProduct);
                }
            } catch (Exception e) {
                // FIXME: Use a proper logging framework
                System.err.println("Error updating product " + productDto.getId() + ": " + e.getMessage());
                errors.add("Error updating product " + productDto.getId() + ": " + e.getMessage());
            } finally {
                processedCount.incrementAndGet();
            }
        });
        
        // If there were any errors, log them but don't fail the entire operation
        if (!errors.isEmpty()) {
            System.err.println("Bulk update completed with errors: " + String.join("; ", errors));
        }
        
        return updatedProducts;
    }

    /**
     * Bulk delete products
     *
     * @param productIds List of product IDs to delete
     */
    @Transactional
    public void bulkDeleteProducts(List<Long> productIds) {
        if (productIds == null || productIds.isEmpty()) {
            return;
        }
        
        List<String> errors = new ArrayList<>();
        AtomicInteger processedCount = new AtomicInteger(0);
        
        // Process each product deletion
        productIds.forEach(productId -> {
            try {
                productService.deleteProduct(productId);
            } catch (Exception e) {
                // FIXME: Use a proper logging framework
                System.err.println("Error deleting product " + productId + ": " + e.getMessage());
                errors.add("Error deleting product " + productId + ": " + e.getMessage());
            } finally {
                processedCount.incrementAndGet();
            }
        });
        
        // If there were any errors, log them but don't fail the entire operation
        if (!errors.isEmpty()) {
            System.err.println("Bulk delete completed with errors: " + String.join("; ", errors));
        }
    }

    /**
     * Validate bulk import data
     *
     * @param products List of products to validate
     * @return List of validation error messages (empty if validation passed)
     */
    public List<String> validateBulkImport(List<ProductDto> products) {
        List<String> validationErrors = new ArrayList<>();
        
        if (products == null || products.isEmpty()) {
            validationErrors.add("No products to import");
            return validationErrors;
        }
        
        // Track seen SKUs to ensure uniqueness within the import batch
        List<String> seenSkus = new ArrayList<>();
        
        // Validate each product
        for (int i = 0; i < products.size(); i++) {
            ProductDto product = products.get(i);
            
            // Check for minimum required fields
            if (product.getSku() == null || product.getSku().trim().isEmpty()) {
                validationErrors.add("Product at index " + i + " is missing SKU");
                continue;
            }
            
            if (product.getName() == null || product.getName().trim().isEmpty()) {
                validationErrors.add("Product at index " + i + " is missing name");
                continue;
            }
            
            // Validate price
            if (product.getPrice() == null || product.getPrice().compareTo(BigDecimal.ZERO) < 0) {
                validationErrors.add("Product at index " + i + " has invalid price");
                continue;
            }
            
            // Check for duplicate SKUs within the import batch
            if (seenSkus.contains(product.getSku())) {
                validationErrors.add("Duplicate SKU found in import data: " + product.getSku());
                continue;
            }
            seenSkus.add(product.getSku());
            
            // Check if SKU already exists in database (for new products)
            if (product.getId() == null && !productService.isSkuUnique(product.getSku(), null)) {
                validationErrors.add("SKU already exists in database: " + product.getSku());
            }
        }
        
        return validationErrors;
    }
    
    /**
     * Process product import by creating or updating products
     * 
     * @param productsToImport List of products to import
     * @return List of created/updated products
     */
    private List<ProductDto> processProductImport(List<ProductDto> productsToImport) {
        List<ProductDto> processedProducts = new ArrayList<>();
        List<String> errors = new ArrayList<>();
        
        for (ProductDto productDto : productsToImport) {
            try {
                ProductDto processedProduct;
                
                if (productDto.getId() != null) {
                    // Update existing product
                    processedProduct = productService.updateProduct(productDto.getId(), productDto);
                } else {
                    // Create new product
                    processedProduct = productService.createProduct(productDto);
                }
                
                processedProducts.add(processedProduct);
                
            } catch (Exception e) {
                // Log error and continue processing other products
                String errorMsg = "Error processing product " + productDto.getSku() + ": " + e.getMessage();
                System.err.println(errorMsg);
                errors.add(errorMsg);
            }
        }
        
        // If there were any errors, log them
        if (!errors.isEmpty()) {
            // TODO: Consider how to better handle partial success scenarios
            System.err.println("Product import completed with errors: " + String.join("; ", errors));
        }
        
        return processedProducts;
    }
    
    /**
     * Fetch products for export based on product IDs
     * 
     * @param productIds List of product IDs to export (empty list means all products)
     * @return List of products to export
     */
    private List<ProductDto> fetchProductsForExport(List<Long> productIds) {
        List<ProductDto> productsToExport = new ArrayList<>();
        
        if (productIds == null || productIds.isEmpty()) {
            // Export all products - use pagination to handle large datasets
            int page = 0;
            int size = 100; // Process in batches of 100
            List<ProductDto> batch;
            
            do {
                batch = productService.getAllProducts(page, size);
                productsToExport.addAll(batch);
                page++;
            } while (!batch.isEmpty() && batch.size() == size);
            
        } else {
            // Export only the specified products
            productsToExport = productIds.stream()
                    .map(productService::getProductById)
                    .filter(productDto -> productDto != null)
                    .collect(Collectors.toList());
        }
        
        return productsToExport;
    }
}