package com.gradlemedium207.productcatalog.util;

import com.gradlemedium207.productcatalog.dto.CategoryDto;
import com.gradlemedium207.productcatalog.dto.ProductAttributeDto;
import com.gradlemedium207.productcatalog.dto.ProductDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.math.BigDecimal;
import java.util.*;

/**
 * Utility class for CSV file operations in bulk product management.
 * This class provides methods to parse CSV files to product list, generate CSV content from product list,
 * and validate CSV headers.
 *
 * @author gradlemedium207
 * @version 1.0
 */
public class CsvUtils {

    private static final Logger logger = LoggerFactory.getLogger(CsvUtils.class);
    private static final String CSV_DELIMITER = ",";
    private static final String ATTRIBUTE_SEPARATOR = "|";
    private static final String ATTRIBUTE_KEY_VALUE_SEPARATOR = ":";
    
    // CSV header constants
    private static final String ID_HEADER = "id";
    private static final String NAME_HEADER = "name";
    private static final String DESCRIPTION_HEADER = "description";
    private static final String SKU_HEADER = "sku";
    private static final String PRICE_HEADER = "price";
    private static final String CATEGORY_ID_HEADER = "categoryId";
    private static final String CATEGORY_NAME_HEADER = "categoryName";
    private static final String BRAND_HEADER = "brand";
    private static final String WEIGHT_HEADER = "weight";
    private static final String DIMENSIONS_HEADER = "dimensions";
    private static final String IS_ACTIVE_HEADER = "isActive";
    private static final String ATTRIBUTES_HEADER = "attributes";

    /**
     * Private constructor to prevent instantiation
     */
    private CsvUtils() {
        throw new IllegalStateException("Utility class");
    }

    /**
     * Parse CSV content to product list
     *
     * @param csvContent CSV content as string
     * @return List of ProductDto objects
     * @throws IOException if there is an error reading the CSV
     */
    public static List<ProductDto> parseCsvToProductList(String csvContent) throws IOException {
        if (csvContent == null || csvContent.trim().isEmpty()) {
            logger.warn("Empty CSV content provided");
            return Collections.emptyList();
        }

        List<ProductDto> products = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new StringReader(csvContent))) {
            String headerLine = reader.readLine();
            if (headerLine == null || headerLine.trim().isEmpty()) {
                logger.warn("CSV content has no header line");
                return Collections.emptyList();
            }
            
            String[] headers = headerLine.split(CSV_DELIMITER);
            if (!validateCsvHeaders(headers)) {
                logger.error("Invalid CSV headers");
                throw new IllegalArgumentException("Invalid CSV headers. Required headers are missing.");
            }

            // Create a map for header positions
            Map<String, Integer> headerMap = createHeaderMap(headers);
            
            String line;
            int lineNumber = 1;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                try {
                    String[] values = parseCSVLine(line);
                    ProductDto product = mapToProduct(values, headerMap);
                    if (product != null) {
                        products.add(product);
                    }
                } catch (Exception e) {
                    logger.error("Error parsing CSV line {}: {}", lineNumber, line, e);
                    // Continue processing other lines despite errors
                }
            }
        }
        
        return products;
    }

    /**
     * Parse a multipart file to product list
     *
     * @param file MultipartFile containing CSV data
     * @return List of ProductDto objects
     * @throws IOException if there is an error reading the file
     */
    public static List<ProductDto> parseMultipartFileToCsv(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            logger.warn("Empty or null file provided");
            return Collections.emptyList();
        }
        
        String csvContent = new String(file.getBytes());
        return parseCsvToProductList(csvContent);
    }
    
    /**
     * Generate CSV content from product list
     *
     * @param products List of ProductDto objects
     * @return CSV content as string
     */
    public static String generateCsvFromProductList(List<ProductDto> products) {
        if (products == null || products.isEmpty()) {
            logger.warn("Empty product list provided for CSV generation");
            return getHeadersLine();
        }
        
        StringBuilder csvBuilder = new StringBuilder();
        csvBuilder.append(getHeadersLine()).append("\n");
        
        for (ProductDto product : products) {
            try {
                csvBuilder.append(convertProductToCsvLine(product)).append("\n");
            } catch (Exception e) {
                logger.error("Error converting product to CSV: {}", product, e);
                // Continue with other products despite errors
            }
        }
        
        return csvBuilder.toString();
    }

    /**
     * Generate CSV bytes from product list
     *
     * @param products List of ProductDto objects
     * @return CSV content as byte array
     */
    public static byte[] generateCsvBytes(List<ProductDto> products) {
        return generateCsvFromProductList(products).getBytes();
    }

    /**
     * Validate CSV headers
     *
     * @param headers Array of header strings
     * @return true if headers are valid, false otherwise
     */
    public static boolean validateCsvHeaders(String[] headers) {
        if (headers == null || headers.length == 0) {
            return false;
        }
        
        // Required headers for minimal product info
        Set<String> requiredHeaders = new HashSet<>(Arrays.asList(
                NAME_HEADER,
                SKU_HEADER,
                PRICE_HEADER
        ));
        
        Set<String> headerSet = new HashSet<>(Arrays.asList(headers));
        return headerSet.containsAll(requiredHeaders);
    }

    /**
     * Get expected CSV headers
     *
     * @return Array of expected header strings
     */
    public static String[] getCsvHeaders() {
        return new String[]{
                ID_HEADER,
                NAME_HEADER,
                DESCRIPTION_HEADER,
                SKU_HEADER,
                PRICE_HEADER,
                CATEGORY_ID_HEADER,
                CATEGORY_NAME_HEADER,
                BRAND_HEADER,
                WEIGHT_HEADER,
                DIMENSIONS_HEADER,
                IS_ACTIVE_HEADER,
                ATTRIBUTES_HEADER
        };
    }

    /**
     * Helper method to create a header-to-position mapping
     * 
     * @param headers Array of CSV headers
     * @return Map of header names to their positions
     */
    private static Map<String, Integer> createHeaderMap(String[] headers) {
        Map<String, Integer> headerMap = new HashMap<>();
        for (int i = 0; i < headers.length; i++) {
            headerMap.put(headers[i].trim(), i);
        }
        return headerMap;
    }
    
    /**
     * Convert a product to CSV line
     * 
     * @param product Product to convert
     * @return CSV line representation of the product
     */
    private static String convertProductToCsvLine(ProductDto product) {
        StringBuilder lineBuilder = new StringBuilder();
        
        // Add all fields in the correct order
        lineBuilder.append(product.getId() != null ? product.getId() : "").append(CSV_DELIMITER);
        lineBuilder.append(escapeCSVField(product.getName())).append(CSV_DELIMITER);
        lineBuilder.append(escapeCSVField(product.getDescription())).append(CSV_DELIMITER);
        lineBuilder.append(escapeCSVField(product.getSku())).append(CSV_DELIMITER);
        lineBuilder.append(product.getPrice() != null ? product.getPrice() : "").append(CSV_DELIMITER);
        
        // Handle category
        if (product.getCategory() != null) {
            lineBuilder.append(product.getCategory().getId() != null ? product.getCategory().getId() : "").append(CSV_DELIMITER);
            lineBuilder.append(escapeCSVField(product.getCategory().getName())).append(CSV_DELIMITER);
        } else {
            lineBuilder.append(CSV_DELIMITER).append(CSV_DELIMITER);
        }
        
        lineBuilder.append(escapeCSVField(product.getBrand())).append(CSV_DELIMITER);
        lineBuilder.append(product.getWeight() != null ? product.getWeight() : "").append(CSV_DELIMITER);
        lineBuilder.append(escapeCSVField(product.getDimensions())).append(CSV_DELIMITER);
        lineBuilder.append(product.getIsActive() != null ? product.getIsActive() : "true").append(CSV_DELIMITER);
        
        // Handle attributes
        if (product.getAttributes() != null && !product.getAttributes().isEmpty()) {
            StringBuilder attrBuilder = new StringBuilder();
            for (int i = 0; i < product.getAttributes().size(); i++) {
                ProductAttributeDto attr = product.getAttributes().get(i);
                attrBuilder.append(escapeCSVField(attr.getAttributeName()))
                           .append(ATTRIBUTE_KEY_VALUE_SEPARATOR)
                           .append(escapeCSVField(attr.getAttributeValue()));
                
                if (i < product.getAttributes().size() - 1) {
                    attrBuilder.append(ATTRIBUTE_SEPARATOR);
                }
            }
            lineBuilder.append(escapeCSVField(attrBuilder.toString()));
        }
        
        return lineBuilder.toString();
    }
    
    /**
     * Map CSV values to a Product DTO
     * 
     * @param values Array of CSV values
     * @param headerMap Map of header names to their positions
     * @return ProductDto object
     */
    private static ProductDto mapToProduct(String[] values, Map<String, Integer> headerMap) {
        ProductDto product = new ProductDto();
        
        // Set ID if available
        if (headerMap.containsKey(ID_HEADER) && headerMap.get(ID_HEADER) < values.length) {
            String idStr = values[headerMap.get(ID_HEADER)];
            if (idStr != null && !idStr.trim().isEmpty()) {
                try {
                    product.setId(Long.parseLong(idStr.trim()));
                } catch (NumberFormatException e) {
                    logger.warn("Invalid product ID format: {}", idStr);
                }
            }
        }
        
        // Set required fields
        if (headerMap.containsKey(NAME_HEADER) && headerMap.get(NAME_HEADER) < values.length) {
            product.setName(values[headerMap.get(NAME_HEADER)]);
        } else {
            logger.warn("Missing required field: name");
            return null; // Name is required
        }
        
        if (headerMap.containsKey(SKU_HEADER) && headerMap.get(SKU_HEADER) < values.length) {
            product.setSku(values[headerMap.get(SKU_HEADER)]);
        } else {
            logger.warn("Missing required field: sku");
            return null; // SKU is required
        }
        
        if (headerMap.containsKey(PRICE_HEADER) && headerMap.get(PRICE_HEADER) < values.length) {
            String priceStr = values[headerMap.get(PRICE_HEADER)];
            if (priceStr != null && !priceStr.trim().isEmpty()) {
                try {
                    product.setPrice(new BigDecimal(priceStr.trim()));
                } catch (NumberFormatException e) {
                    logger.warn("Invalid price format: {}", priceStr);
                    return null; // Price is required and must be valid
                }
            } else {
                logger.warn("Missing required field: price");
                return null; // Price is required
            }
        } else {
            logger.warn("Missing required field: price");
            return null; // Price is required
        }
        
        // Set optional fields
        if (headerMap.containsKey(DESCRIPTION_HEADER) && headerMap.get(DESCRIPTION_HEADER) < values.length) {
            product.setDescription(values[headerMap.get(DESCRIPTION_HEADER)]);
        }
        
        // Handle category
        CategoryDto category = new CategoryDto();
        boolean hasCategory = false;
        
        if (headerMap.containsKey(CATEGORY_ID_HEADER) && headerMap.get(CATEGORY_ID_HEADER) < values.length) {
            String categoryIdStr = values[headerMap.get(CATEGORY_ID_HEADER)];
            if (categoryIdStr != null && !categoryIdStr.trim().isEmpty()) {
                try {
                    category.setId(Long.parseLong(categoryIdStr.trim()));
                    hasCategory = true;
                } catch (NumberFormatException e) {
                    logger.warn("Invalid category ID format: {}", categoryIdStr);
                }
            }
        }
        
        if (headerMap.containsKey(CATEGORY_NAME_HEADER) && headerMap.get(CATEGORY_NAME_HEADER) < values.length) {
            String categoryName = values[headerMap.get(CATEGORY_NAME_HEADER)];
            if (categoryName != null && !categoryName.trim().isEmpty()) {
                category.setName(categoryName);
                hasCategory = true;
            }
        }
        
        if (hasCategory) {
            product.setCategory(category);
        }
        
        // Set other optional fields
        if (headerMap.containsKey(BRAND_HEADER) && headerMap.get(BRAND_HEADER) < values.length) {
            product.setBrand(values[headerMap.get(BRAND_HEADER)]);
        }
        
        if (headerMap.containsKey(WEIGHT_HEADER) && headerMap.get(WEIGHT_HEADER) < values.length) {
            String weightStr = values[headerMap.get(WEIGHT_HEADER)];
            if (weightStr != null && !weightStr.trim().isEmpty()) {
                try {
                    product.setWeight(Double.parseDouble(weightStr.trim()));
                } catch (NumberFormatException e) {
                    logger.warn("Invalid weight format: {}", weightStr);
                }
            }
        }
        
        if (headerMap.containsKey(DIMENSIONS_HEADER) && headerMap.get(DIMENSIONS_HEADER) < values.length) {
            product.setDimensions(values[headerMap.get(DIMENSIONS_HEADER)]);
        }
        
        if (headerMap.containsKey(IS_ACTIVE_HEADER) && headerMap.get(IS_ACTIVE_HEADER) < values.length) {
            String isActiveStr = values[headerMap.get(IS_ACTIVE_HEADER)];
            if (isActiveStr != null && !isActiveStr.trim().isEmpty()) {
                product.setIsActive(Boolean.parseBoolean(isActiveStr.trim()));
            }
        }
        
        // Handle attributes
        if (headerMap.containsKey(ATTRIBUTES_HEADER) && headerMap.get(ATTRIBUTES_HEADER) < values.length) {
            String attributesStr = values[headerMap.get(ATTRIBUTES_HEADER)];
            if (attributesStr != null && !attributesStr.trim().isEmpty()) {
                String[] attributePairs = attributesStr.split("\\" + ATTRIBUTE_SEPARATOR);
                for (String pair : attributePairs) {
                    String[] keyValue = pair.split(ATTRIBUTE_KEY_VALUE_SEPARATOR);
                    if (keyValue.length == 2) {
                        ProductAttributeDto attribute = new ProductAttributeDto();
                        attribute.setAttributeName(keyValue[0].trim());
                        attribute.setAttributeValue(keyValue[1].trim());
                        attribute.setAttributeType("STRING"); // Default type
                        product.addAttribute(attribute);
                    }
                }
            }
        }
        
        return product;
    }
    
    /**
     * Get the CSV headers line
     * 
     * @return CSV headers as string
     */
    private static String getHeadersLine() {
        return String.join(CSV_DELIMITER, getCsvHeaders());
    }

    /**
     * Parse CSV line handling quoted values
     * 
     * @param line CSV line to parse
     * @return Array of values
     */
    private static String[] parseCSVLine(String line) {
        List<String> values = new ArrayList<>();
        boolean inQuotes = false;
        StringBuilder currentValue = new StringBuilder();
        
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            
            if (c == '"') {
                // Toggle quote mode
                inQuotes = !inQuotes;
                // Add quote for quoted strings
                currentValue.append(c);
            } else if (c == ',' && !inQuotes) {
                // End of field
                values.add(unescapeCSVField(currentValue.toString()));
                currentValue = new StringBuilder();
            } else {
                currentValue.append(c);
            }
        }
        
        // Add the last value
        values.add(unescapeCSVField(currentValue.toString()));
        
        return values.toArray(new String[0]);
    }
    
    /**
     * Escape a field for CSV output
     * 
     * @param field Field to escape
     * @return Escaped field
     */
    private static String escapeCSVField(String field) {
        if (field == null) {
            return "";
        }
        
        // If field contains delimiter, quotes, or newlines, enclose in quotes
        if (field.contains(CSV_DELIMITER) || field.contains("\"") || field.contains("\n")) {
            return "\"" + field.replace("\"", "\"\"") + "\"";
        }
        
        return field;
    }
    
    /**
     * Unescape a CSV field from the input
     * 
     * @param field Field to unescape
     * @return Unescaped field
     */
    private static String unescapeCSVField(String field) {
        if (field == null || field.isEmpty()) {
            return "";
        }
        
        // Remove surrounding quotes if present and unescape double quotes
        if (field.startsWith("\"") && field.endsWith("\"")) {
            String withoutQuotes = field.substring(1, field.length() - 1);
            return withoutQuotes.replace("\"\"", "\"");
        }
        
        return field;
    }
    
    /**
     * Parse products CSV file
     *
     * @param csvFile MultipartFile containing CSV data
     * @return List of ProductDto objects
     * @throws IOException if there is an error reading the file
     */
    public List<ProductDto> parseProductsCsv(MultipartFile csvFile) throws IOException {
        return parseMultipartFileToCsv(csvFile);
    }
    
    /**
     * Convert products to CSV content
     *
     * @param products List of ProductDto objects
     * @return CSV content as byte array
     */
    public byte[] convertProductsToCsv(List<ProductDto> products) {
        return generateCsvBytes(products);
    }
}