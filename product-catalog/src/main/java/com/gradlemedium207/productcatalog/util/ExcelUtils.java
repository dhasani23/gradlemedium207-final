package com.gradlemedium207.productcatalog.util;

import com.gradlemedium207.productcatalog.dto.CategoryDto;
import com.gradlemedium207.productcatalog.dto.ProductAttributeDto;
import com.gradlemedium207.productcatalog.dto.ProductDto;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Utility class for Excel file operations in bulk product management.
 * Provides methods for parsing product data from Excel files and generating Excel files from product lists.
 * 
 * @author gradlemedium207
 * @version 1.0
 */
public class ExcelUtils {
    
    private static final Logger logger = LoggerFactory.getLogger(ExcelUtils.class);
    
    // Excel headers for product import/export
    private static final String[] EXPECTED_HEADERS = {
            "ID", "Name", "Description", "SKU", "Price", "Category ID", "Category Name", 
            "Brand", "Weight", "Dimensions", "Is Active", "Average Rating", "Review Count",
            "Attributes" // Attributes will be processed separately
    };
    
    // Column indices for better readability when accessing specific columns
    private static final int COL_ID = 0;
    private static final int COL_NAME = 1;
    private static final int COL_DESCRIPTION = 2;
    private static final int COL_SKU = 3;
    private static final int COL_PRICE = 4;
    private static final int COL_CATEGORY_ID = 5;
    private static final int COL_CATEGORY_NAME = 6;
    private static final int COL_BRAND = 7;
    private static final int COL_WEIGHT = 8;
    private static final int COL_DIMENSIONS = 9;
    private static final int COL_IS_ACTIVE = 10;
    private static final int COL_AVG_RATING = 11;
    private static final int COL_REVIEW_COUNT = 12;
    private static final int COL_ATTRIBUTES = 13;
    
    /**
     * Private constructor to prevent instantiation
     */
    private ExcelUtils() {
        throw new IllegalStateException("Utility class");
    }
    
    /**
     * Parse Excel file to product list
     * 
     * @param excelFile The uploaded Excel file
     * @return List of ProductDto objects
     * @throws IOException If there's an error reading the file
     */
    public static List<ProductDto> parseExcelToProductList(MultipartFile excelFile) throws IOException {
        try (InputStream inputStream = excelFile.getInputStream()) {
            Workbook workbook = WorkbookFactory.create(inputStream);
            return readWorkbook(workbook);
        } catch (Exception e) {
            logger.error("Error parsing Excel file", e);
            throw new IOException("Failed to parse Excel file: " + e.getMessage(), e);
        }
    }
    
    /**
     * Generate Excel bytes from product list
     * 
     * @param products List of products to export
     * @return Excel file as byte array
     * @throws IOException If there's an error generating the Excel file
     */
    public static byte[] generateExcelFromProductList(List<ProductDto> products) throws IOException {
        Workbook workbook = createWorkbook(products);
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        
        try {
            workbook.write(outputStream);
            return outputStream.toByteArray();
        } catch (Exception e) {
            logger.error("Error generating Excel file", e);
            throw new IOException("Failed to generate Excel file: " + e.getMessage(), e);
        } finally {
            workbook.close();
            outputStream.close();
        }
    }
    
    /**
     * Validate Excel headers against expected headers
     * 
     * @param headers Array of header strings to validate
     * @return true if headers match expected format, false otherwise
     */
    public static boolean validateExcelHeaders(String[] headers) {
        if (headers == null || headers.length < EXPECTED_HEADERS.length) {
            logger.warn("Invalid headers: length mismatch. Expected {} but got {}", 
                    EXPECTED_HEADERS.length, headers != null ? headers.length : 0);
            return false;
        }
        
        for (int i = 0; i < EXPECTED_HEADERS.length; i++) {
            if (!EXPECTED_HEADERS[i].equalsIgnoreCase(headers[i])) {
                logger.warn("Header mismatch at position {}: expected '{}' but got '{}'", 
                        i, EXPECTED_HEADERS[i], headers[i]);
                return false;
            }
        }
        
        return true;
    }
    
    /**
     * Get expected Excel headers
     * 
     * @return Array of expected header strings
     */
    public static String[] getExcelHeaders() {
        return Arrays.copyOf(EXPECTED_HEADERS, EXPECTED_HEADERS.length);
    }
    
    /**
     * Create Excel workbook from product list
     * 
     * @param products List of products to include in workbook
     * @return Workbook object with product data
     */
    public static Workbook createWorkbook(List<ProductDto> products) {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Products");
        
        // Create header styles
        CellStyle headerStyle = workbook.createCellStyle();
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);
        headerStyle.setFillForegroundColor(IndexedColors.LIGHT_BLUE.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        
        // Create header row
        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < EXPECTED_HEADERS.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(EXPECTED_HEADERS[i]);
            cell.setCellStyle(headerStyle);
        }
        
        // Create data rows
        int rowNum = 1;
        for (ProductDto product : products) {
            Row row = sheet.createRow(rowNum++);
            
            // Set cell values from product properties
            setCellValue(row.createCell(COL_ID), product.getId());
            setCellValue(row.createCell(COL_NAME), product.getName());
            setCellValue(row.createCell(COL_DESCRIPTION), product.getDescription());
            setCellValue(row.createCell(COL_SKU), product.getSku());
            setCellValue(row.createCell(COL_PRICE), product.getPrice() != null ? product.getPrice().doubleValue() : null);
            
            // Category information
            if (product.getCategory() != null) {
                setCellValue(row.createCell(COL_CATEGORY_ID), product.getCategory().getId());
                setCellValue(row.createCell(COL_CATEGORY_NAME), product.getCategory().getName());
            }
            
            setCellValue(row.createCell(COL_BRAND), product.getBrand());
            setCellValue(row.createCell(COL_WEIGHT), product.getWeight());
            setCellValue(row.createCell(COL_DIMENSIONS), product.getDimensions());
            setCellValue(row.createCell(COL_IS_ACTIVE), product.getIsActive());
            setCellValue(row.createCell(COL_AVG_RATING), product.getAverageRating());
            setCellValue(row.createCell(COL_REVIEW_COUNT), product.getReviewCount());
            
            // Convert attributes to string format
            String attributesStr = "";
            if (product.getAttributes() != null && !product.getAttributes().isEmpty()) {
                attributesStr = product.getAttributes().stream()
                        .map(attr -> attr.getAttributeName() + ":" + attr.getAttributeValue())
                        .collect(Collectors.joining(";"));
            }
            setCellValue(row.createCell(COL_ATTRIBUTES), attributesStr);
        }
        
        // Auto-size columns
        for (int i = 0; i < EXPECTED_HEADERS.length; i++) {
            sheet.autoSizeColumn(i);
        }
        
        return workbook;
    }
    
    /**
     * Read product list from Excel workbook
     * 
     * @param workbook Workbook to read data from
     * @return List of ProductDto objects
     * @throws IOException If there's an error processing the workbook
     */
    public static List<ProductDto> readWorkbook(Workbook workbook) throws IOException {
        List<ProductDto> products = new ArrayList<>();
        Sheet sheet = workbook.getSheetAt(0);
        
        // Validate headers
        Row headerRow = sheet.getRow(0);
        if (headerRow == null) {
            throw new IOException("Excel file has no header row");
        }
        
        String[] headers = new String[headerRow.getLastCellNum()];
        for (int i = 0; i < headerRow.getLastCellNum(); i++) {
            Cell cell = headerRow.getCell(i);
            headers[i] = cell != null ? cell.getStringCellValue() : "";
        }
        
        if (!validateExcelHeaders(headers)) {
            throw new IOException("Invalid Excel header format");
        }
        
        // Read data rows
        int lastRowNum = sheet.getLastRowNum();
        for (int i = 1; i <= lastRowNum; i++) {
            Row row = sheet.getRow(i);
            if (row == null) continue;
            
            try {
                ProductDto product = new ProductDto();
                
                // Extract values from cells
                product.setId(getLongCellValue(row.getCell(COL_ID)));
                product.setName(getStringCellValue(row.getCell(COL_NAME)));
                product.setDescription(getStringCellValue(row.getCell(COL_DESCRIPTION)));
                product.setSku(getStringCellValue(row.getCell(COL_SKU)));
                
                // Price handling
                Double priceValue = getDoubleCellValue(row.getCell(COL_PRICE));
                if (priceValue != null) {
                    product.setPrice(BigDecimal.valueOf(priceValue));
                }
                
                // Category handling
                Long categoryId = getLongCellValue(row.getCell(COL_CATEGORY_ID));
                String categoryName = getStringCellValue(row.getCell(COL_CATEGORY_NAME));
                if (categoryId != null || categoryName != null) {
                    CategoryDto category = new CategoryDto();
                    category.setId(categoryId);
                    category.setName(categoryName);
                    product.setCategory(category);
                }
                
                product.setBrand(getStringCellValue(row.getCell(COL_BRAND)));
                product.setWeight(getDoubleCellValue(row.getCell(COL_WEIGHT)));
                product.setDimensions(getStringCellValue(row.getCell(COL_DIMENSIONS)));
                product.setIsActive(getBooleanCellValue(row.getCell(COL_IS_ACTIVE)));
                product.setAverageRating(getDoubleCellValue(row.getCell(COL_AVG_RATING)));
                
                // Review count handling
                Double reviewCountDouble = getDoubleCellValue(row.getCell(COL_REVIEW_COUNT));
                if (reviewCountDouble != null) {
                    product.setReviewCount(reviewCountDouble.intValue());
                }
                
                // Process attributes
                String attributesStr = getStringCellValue(row.getCell(COL_ATTRIBUTES));
                if (attributesStr != null && !attributesStr.isEmpty()) {
                    String[] attributePairs = attributesStr.split(";");
                    for (String pair : attributePairs) {
                        String[] keyValue = pair.split(":");
                        if (keyValue.length == 2) {
                            ProductAttributeDto attribute = new ProductAttributeDto();
                            attribute.setAttributeName(keyValue[0].trim());
                            attribute.setAttributeValue(keyValue[1].trim());
                            // Default type - can be enhanced if needed
                            attribute.setAttributeType("STRING");
                            product.addAttribute(attribute);
                        }
                    }
                }
                
                products.add(product);
            } catch (Exception e) {
                logger.warn("Error reading row {}: {}", i, e.getMessage());
                // Continue with next row to be resilient against minor data issues
            }
        }
        
        return products;
    }
    
    /**
     * Helper method to set cell value based on object type
     * 
     * @param cell The cell to set value for
     * @param value The value to set
     */
    private static void setCellValue(Cell cell, Object value) {
        if (value == null) {
            cell.setCellValue("");
        } else if (value instanceof String) {
            cell.setCellValue((String) value);
        } else if (value instanceof Number) {
            cell.setCellValue(((Number) value).doubleValue());
        } else if (value instanceof Boolean) {
            cell.setCellValue((Boolean) value);
        } else {
            cell.setCellValue(value.toString());
        }
    }
    
    /**
     * Extract string value from cell
     * 
     * @param cell The cell to extract from
     * @return String value, or null if cell is empty
     */
    private static String getStringCellValue(Cell cell) {
        if (cell == null) return null;
        
        switch (cell.getCellTypeEnum()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                return String.valueOf(cell.getNumericCellValue());
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                try {
                    return cell.getStringCellValue();
                } catch (Exception e) {
                    return String.valueOf(cell.getNumericCellValue());
                }
            default:
                return null;
        }
    }
    
    /**
     * Extract double value from cell
     * 
     * @param cell The cell to extract from
     * @return Double value, or null if cell is empty or non-numeric
     */
    private static Double getDoubleCellValue(Cell cell) {
        if (cell == null) return null;
        
        try {
            switch (cell.getCellTypeEnum()) {
                case NUMERIC:
                    return cell.getNumericCellValue();
                case STRING:
                    String value = cell.getStringCellValue();
                    if (value == null || value.isEmpty()) return null;
                    return Double.parseDouble(value);
                case FORMULA:
                    return cell.getNumericCellValue();
                default:
                    return null;
            }
        } catch (Exception e) {
            return null;
        }
    }
    
    /**
     * Extract long value from cell
     * 
     * @param cell The cell to extract from
     * @return Long value, or null if cell is empty or non-numeric
     */
    private static Long getLongCellValue(Cell cell) {
        Double value = getDoubleCellValue(cell);
        return value != null ? value.longValue() : null;
    }
    
    /**
     * Extract boolean value from cell
     * 
     * @param cell The cell to extract from
     * @return Boolean value, defaulting to true if cell is empty
     */
    private static Boolean getBooleanCellValue(Cell cell) {
        if (cell == null) return true; // Default to true if missing
        
        switch (cell.getCellTypeEnum()) {
            case BOOLEAN:
                return cell.getBooleanCellValue();
            case STRING:
                String value = cell.getStringCellValue();
                if (value == null || value.isEmpty()) return true;
                return Boolean.parseBoolean(value) || "yes".equalsIgnoreCase(value) || "1".equals(value);
            case NUMERIC:
                return cell.getNumericCellValue() > 0;
            default:
                return true;
        }
    }
    
    /**
     * Parse Excel file with product data
     * 
     * @param excelFile MultipartFile containing Excel data
     * @return List of ProductDto objects
     * @throws IOException if there is an error reading the file
     */
    public List<ProductDto> parseProductsExcel(MultipartFile excelFile) throws IOException {
        return parseExcelToProductList(excelFile);
    }
    
    /**
     * Convert products to Excel content
     * 
     * @param products List of ProductDto objects
     * @return Excel content as byte array
     * @throws IOException if there is an error generating the Excel file
     */
    public byte[] convertProductsToExcel(List<ProductDto> products) throws IOException {
        return generateExcelFromProductList(products);
    }
}