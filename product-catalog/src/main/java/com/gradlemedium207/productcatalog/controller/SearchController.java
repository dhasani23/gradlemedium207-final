package com.gradlemedium207.productcatalog.controller;

import com.gradlemedium207.productcatalog.dto.ProductDto;
import com.gradlemedium207.productcatalog.dto.SearchCriteriaDto;
import com.gradlemedium207.productcatalog.service.ProductSearchService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * REST controller for product search and filtering operations.
 * Provides endpoints for searching products using various criteria,
 * filtering products, and getting search suggestions.
 */
@RestController
@RequestMapping("/api/search")
public class SearchController {
    
    private static final Logger logger = LoggerFactory.getLogger(SearchController.class);
    
    @Autowired
    private ProductSearchService productSearchService;
    
    /**
     * Search products using detailed search criteria
     *
     * @param searchCriteria the search criteria containing various filters
     * @return ResponseEntity with list of matching products
     */
    @PostMapping("/products")
    public ResponseEntity<List<ProductDto>> searchProducts(@RequestBody SearchCriteriaDto searchCriteria) {
        logger.info("Searching products with criteria: {}", searchCriteria);
        
        try {
            List<ProductDto> results = productSearchService.searchProducts(searchCriteria);
            
            if (results.isEmpty()) {
                logger.debug("No products found matching the criteria");
                return new ResponseEntity<>(new ArrayList<>(), HttpStatus.OK);
            }
            
            logger.debug("Found {} products matching the criteria", results.size());
            return new ResponseEntity<>(results, HttpStatus.OK);
        } catch (Exception e) {
            logger.error("Error searching products: {}", e.getMessage(), e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Search products by name
     *
     * @param name the product name to search for
     * @return ResponseEntity with list of matching products
     */
    @GetMapping("/products/byName")
    public ResponseEntity<List<ProductDto>> searchProductsByName(@RequestParam String name) {
        logger.info("Searching products by name: {}", name);
        
        if (name == null || name.trim().isEmpty()) {
            return new ResponseEntity<>(new ArrayList<>(), HttpStatus.BAD_REQUEST);
        }
        
        try {
            List<ProductDto> results = productSearchService.searchProductsByName(name);
            
            logger.debug("Found {} products with name containing '{}'", results.size(), name);
            return new ResponseEntity<>(results, HttpStatus.OK);
        } catch (Exception e) {
            logger.error("Error searching products by name: {}", e.getMessage(), e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Filter products using multiple criteria provided as a map
     *
     * @param filters map of filter criteria where key is filter name and value is filter value
     * @return ResponseEntity with list of filtered products
     */
    @PostMapping("/products/filter")
    public ResponseEntity<List<ProductDto>> filterProducts(@RequestBody Map<String, Object> filters) {
        logger.info("Filtering products with criteria: {}", filters);
        
        try {
            // Validate filters
            if (filters == null || filters.isEmpty()) {
                logger.warn("Empty filters provided");
                return new ResponseEntity<>(new ArrayList<>(), HttpStatus.BAD_REQUEST);
            }
            
            List<ProductDto> results = productSearchService.filterProducts(filters);
            
            logger.debug("Found {} products after applying filters", results.size());
            return new ResponseEntity<>(results, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            logger.warn("Invalid filter parameters: {}", e.getMessage());
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            logger.error("Error filtering products: {}", e.getMessage(), e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Get search suggestions based on partial query
     *
     * @param query the partial search query
     * @return ResponseEntity with list of search suggestions
     */
    @GetMapping("/suggestions")
    public ResponseEntity<List<String>> getSearchSuggestions(@RequestParam String query) {
        logger.info("Getting search suggestions for query: {}", query);
        
        if (query == null || query.trim().length() < 2) {
            logger.debug("Query too short for suggestions");
            return new ResponseEntity<>(new ArrayList<>(), HttpStatus.OK);
        }
        
        try {
            List<String> suggestions = productSearchService.getSearchSuggestions(query);
            
            logger.debug("Found {} search suggestions for '{}'", suggestions.size(), query);
            return new ResponseEntity<>(suggestions, HttpStatus.OK);
        } catch (Exception e) {
            logger.error("Error getting search suggestions: {}", e.getMessage(), e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Get popular search terms
     *
     * @return ResponseEntity with list of popular search terms
     */
    @GetMapping("/popular-terms")
    public ResponseEntity<List<String>> getPopularSearchTerms() {
        logger.info("Getting popular search terms");
        
        try {
            // Default limit is 10 popular terms
            List<String> popularTerms = productSearchService.getPopularSearchTerms();
            
            logger.debug("Retrieved {} popular search terms", popularTerms.size());
            return new ResponseEntity<>(popularTerms, HttpStatus.OK);
        } catch (Exception e) {
            logger.error("Error retrieving popular search terms: {}", e.getMessage(), e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Get popular search terms with limit
     *
     * @param limit the maximum number of terms to return
     * @return ResponseEntity with list of popular search terms
     */
    @GetMapping("/popular-terms/{limit}")
    public ResponseEntity<List<String>> getPopularSearchTerms(@PathVariable("limit") int limit) {
        logger.info("Getting {} popular search terms", limit);
        
        if (limit <= 0 || limit > 100) {
            logger.warn("Invalid limit for popular terms: {}, using default", limit);
            limit = 10; // Default to 10 if invalid
        }
        
        try {
            // FIXME: This method doesn't exist in the ProductSearchService yet - implement it
            List<String> popularTerms = productSearchService.getPopularSearchTerms();
            
            // Limit the results to requested size
            List<String> limitedTerms = popularTerms.size() > limit ? 
                    popularTerms.subList(0, limit) : popularTerms;
            
            logger.debug("Retrieved {} popular search terms", limitedTerms.size());
            return new ResponseEntity<>(limitedTerms, HttpStatus.OK);
        } catch (Exception e) {
            logger.error("Error retrieving popular search terms: {}", e.getMessage(), e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}