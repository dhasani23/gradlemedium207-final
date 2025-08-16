package com.gradlemedium207.productcatalog.service;

import com.gradlemedium207.productcatalog.dto.ProductDto;
import com.gradlemedium207.productcatalog.dto.SearchCriteriaDto;
import com.gradlemedium207.productcatalog.mapper.ProductMapper;
import com.gradlemedium207.productcatalog.model.Product;
import com.gradlemedium207.productcatalog.repository.ProductSearchRepository;
import com.gradlemedium207.productcatalog.search.ProductSearchDocument;

import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.sort.SortBuilders;
import org.elasticsearch.search.sort.SortOrder;
import org.elasticsearch.search.suggest.SuggestBuilder;
import org.elasticsearch.search.suggest.SuggestBuilders;
import org.elasticsearch.search.suggest.completion.CompletionSuggestionBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.core.ElasticsearchTemplate;
import org.springframework.data.elasticsearch.core.query.NativeSearchQueryBuilder;
import org.springframework.data.elasticsearch.core.query.SearchQuery;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service for advanced product search and filtering using Elasticsearch.
 * Provides methods for searching, filtering, and managing product search index.
 */
@Service
public class ProductSearchService {

    private static final Logger LOGGER = LoggerFactory.getLogger(ProductSearchService.class);
    
    private final ProductSearchRepository productSearchRepository;
    private final ProductMapper productMapper;
    private final ElasticsearchTemplate elasticsearchTemplate;
    
    /**
     * Constructor with required dependencies
     * 
     * @param productSearchRepository Repository for product search operations
     * @param productMapper Mapper for converting between entities and DTOs
     * @param elasticsearchTemplate Template for advanced Elasticsearch operations
     */
    @Autowired
    public ProductSearchService(
            ProductSearchRepository productSearchRepository,
            ProductMapper productMapper,
            ElasticsearchTemplate elasticsearchTemplate) {
        this.productSearchRepository = productSearchRepository;
        this.productMapper = productMapper;
        this.elasticsearchTemplate = elasticsearchTemplate;
    }
    
    /**
     * Search products using search criteria
     * 
     * @param searchCriteria The search criteria to use
     * @return List of matching products
     */
    public List<ProductDto> searchProducts(SearchCriteriaDto searchCriteria) {
        if (searchCriteria == null) {
            LOGGER.warn("Search criteria is null, returning empty list");
            return Collections.emptyList();
        }
        
        LOGGER.info("Searching products with criteria: {}", searchCriteria);
        
        try {
            // Build a bool query with all the filters
            BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();
            
            // Add text search if query is provided
            if (!StringUtils.isEmpty(searchCriteria.getQuery())) {
                boolQuery.must(QueryBuilders.multiMatchQuery(
                        searchCriteria.getQuery(), 
                        "name^3", "description", "brand", "categoryName")
                );
            }
            
            // Add category filter if provided
            if (!StringUtils.isEmpty(searchCriteria.getCategoryId())) {
                boolQuery.filter(QueryBuilders.termQuery("categoryName", searchCriteria.getCategoryId()));
            }
            
            // Add brand filter if provided
            if (!StringUtils.isEmpty(searchCriteria.getBrand())) {
                boolQuery.filter(QueryBuilders.termQuery("brand", searchCriteria.getBrand()));
            }
            
            // Add price range filter if provided
            if (searchCriteria.getMinPrice() != null && searchCriteria.getMaxPrice() != null) {
                boolQuery.filter(QueryBuilders.rangeQuery("price")
                        .gte(searchCriteria.getMinPrice())
                        .lte(searchCriteria.getMaxPrice())
                );
            } else if (searchCriteria.getMinPrice() != null) {
                boolQuery.filter(QueryBuilders.rangeQuery("price").gte(searchCriteria.getMinPrice()));
            } else if (searchCriteria.getMaxPrice() != null) {
                boolQuery.filter(QueryBuilders.rangeQuery("price").lte(searchCriteria.getMaxPrice()));
            }
            
            // Add tag filters if provided
            if (searchCriteria.getTags() != null && !searchCriteria.getTags().isEmpty()) {
                boolQuery.filter(QueryBuilders.termsQuery("tags", searchCriteria.getTags()));
            }
            
            // Add attribute filters if provided
            if (searchCriteria.getAttributes() != null && !searchCriteria.getAttributes().isEmpty()) {
                for (Map.Entry<String, String> entry : searchCriteria.getAttributes().entrySet()) {
                    boolQuery.filter(QueryBuilders.termQuery("attributes." + entry.getKey(), entry.getValue()));
                }
            }
            
            // Create pageable for pagination
            Pageable pageable = new PageRequest(
                    searchCriteria.getPage(), 
                    searchCriteria.getSize()
            );
            
            // Create the search query
            NativeSearchQueryBuilder searchQueryBuilder = new NativeSearchQueryBuilder()
                    .withQuery(boolQuery)
                    .withPageable(pageable);
            
            // Add sorting if provided
            if (!StringUtils.isEmpty(searchCriteria.getSortBy())) {
                SortOrder sortOrder = "DESC".equalsIgnoreCase(searchCriteria.getSortDirection()) ? 
                        SortOrder.DESC : SortOrder.ASC;
                searchQueryBuilder.withSort(SortBuilders.fieldSort(searchCriteria.getSortBy()).order(sortOrder));
            }
            
            SearchQuery searchQuery = searchQueryBuilder.build();
            
            // Execute search and get results
            List<ProductSearchDocument> searchResults = elasticsearchTemplate.queryForList(
                    searchQuery, 
                    ProductSearchDocument.class
            );
            
            // Convert search documents to DTOs
            return productMapper.toDtoFromSearchDocuments(searchResults);
        } catch (Exception e) {
            LOGGER.error("Error searching products: {}", e.getMessage(), e);
            return Collections.emptyList();
        }
    }
    
    /**
     * Search products by name
     * 
     * @param name The product name to search for
     * @return List of matching products
     */
    public List<ProductDto> searchProductsByName(String name) {
        if (StringUtils.isEmpty(name)) {
            LOGGER.warn("Product name is empty, returning empty list");
            return Collections.emptyList();
        }
        
        LOGGER.info("Searching products by name: {}", name);
        
        try {
            List<ProductSearchDocument> searchResults = productSearchRepository.findByNameContaining(name);
            return productMapper.toDtoFromSearchDocuments(searchResults);
        } catch (Exception e) {
            LOGGER.error("Error searching products by name: {}", e.getMessage(), e);
            return Collections.emptyList();
        }
    }
    
    /**
     * Filter products using multiple criteria
     * 
     * @param filters Map of filter criteria
     * @return List of matching products
     */
    public List<ProductDto> filterProducts(Map<String, Object> filters) {
        if (filters == null || filters.isEmpty()) {
            LOGGER.warn("Filter criteria is empty, returning empty list");
            return Collections.emptyList();
        }
        
        LOGGER.info("Filtering products with criteria: {}", filters);
        
        try {
            // Build a bool query with all the filters
            BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();
            
            // Process each filter
            for (Map.Entry<String, Object> entry : filters.entrySet()) {
                String field = entry.getKey();
                Object value = entry.getValue();
                
                // Handle different filter types
                if ("name".equals(field) && value instanceof String) {
                    boolQuery.must(QueryBuilders.matchQuery(field, value).fuzziness("AUTO"));
                } else if ("price".equals(field) && value instanceof Map) {
                    // Handle price range filter
                    @SuppressWarnings("unchecked")
                    Map<String, Object> priceRange = (Map<String, Object>) value;
                    if (priceRange.containsKey("min") || priceRange.containsKey("max")) {
                        boolQuery.must(QueryBuilders.rangeQuery(field)
                                .from(priceRange.get("min"))
                                .to(priceRange.get("max"))
                        );
                    }
                } else if ("categoryName".equals(field) || "brand".equals(field)) {
                    // Handle exact term filters
                    if (value instanceof String) {
                        boolQuery.filter(QueryBuilders.termQuery(field, value));
                    } else if (value instanceof List) {
                        boolQuery.filter(QueryBuilders.termsQuery(field, (List<?>) value));
                    }
                } else if ("tags".equals(field) && value instanceof List) {
                    // Handle tag filters
                    boolQuery.filter(QueryBuilders.termsQuery(field, (List<?>) value));
                } else {
                    // Handle other filters as term queries
                    boolQuery.filter(QueryBuilders.termQuery(field, value));
                }
            }
            
            // Create the search query
            SearchQuery searchQuery = new NativeSearchQueryBuilder()
                    .withQuery(boolQuery)
                    .withPageable(new PageRequest(0, 100)) // Default pagination
                    .build();
            
            // Execute search and get results
            List<ProductSearchDocument> searchResults = elasticsearchTemplate.queryForList(
                    searchQuery, 
                    ProductSearchDocument.class
            );
            
            // Convert search documents to DTOs
            return productMapper.toDtoFromSearchDocuments(searchResults);
        } catch (Exception e) {
            LOGGER.error("Error filtering products: {}", e.getMessage(), e);
            return Collections.emptyList();
        }
    }
    
    /**
     * Index a product for search
     * 
     * @param product The product to index
     */
    public void indexProduct(Product product) {
        if (product == null) {
            LOGGER.warn("Cannot index null product");
            return;
        }
        
        try {
            LOGGER.info("Indexing product: {}", product.getSku());
            ProductSearchDocument document = productMapper.toSearchDocument(product);
            productSearchRepository.save(document);
            LOGGER.info("Successfully indexed product: {}", product.getSku());
        } catch (Exception e) {
            LOGGER.error("Error indexing product {}: {}", product.getSku(), e.getMessage(), e);
            // FIXME: Consider retrying or queueing failed index operations
            throw new RuntimeException("Failed to index product: " + product.getSku(), e);
        }
    }
    
    /**
     * Remove product from search index
     * 
     * @param productId The ID of the product to remove
     */
    public void removeProductFromIndex(String productId) {
        if (StringUtils.isEmpty(productId)) {
            LOGGER.warn("Cannot remove product with null or empty ID");
            return;
        }
        
        try {
            LOGGER.info("Removing product from index: {}", productId);
            productSearchRepository.delete(productId);
            LOGGER.info("Successfully removed product from index: {}", productId);
        } catch (Exception e) {
            LOGGER.error("Error removing product {} from index: {}", productId, e.getMessage(), e);
            throw new RuntimeException("Failed to remove product from index: " + productId, e);
        }
    }
    
    /**
     * Get search suggestions based on the query
     * 
     * @param query The search query
     * @return List of search suggestions
     */
    public List<String> getSearchSuggestions(String query) {
        if (StringUtils.isEmpty(query)) {
            LOGGER.warn("Search query is empty, returning empty list");
            return Collections.emptyList();
        }
        
        try {
            LOGGER.info("Getting search suggestions for query: {}", query);
            
            // TODO: Implement proper completion suggester when Elasticsearch index is updated with suggest field
            // This is a simple implementation that returns matching product names
            
            // For now, just search for products by name and return the names
            List<ProductSearchDocument> matchingProducts = productSearchRepository.findByNameContaining(query);
            
            return matchingProducts.stream()
                    .map(ProductSearchDocument::getName)
                    .distinct()
                    .limit(10) // Limit suggestions to 10
                    .collect(Collectors.toList());
            
            // FIXME: Implement proper completion suggester like this:
            /*
            CompletionSuggestionBuilder suggestionBuilder = SuggestBuilders
                    .completionSuggestion("suggest")
                    .prefix(query)
                    .size(10);
            
            SuggestBuilder suggestBuilder = new SuggestBuilder();
            suggestBuilder.addSuggestion("product-suggest", suggestionBuilder);
            
            SearchQuery searchQuery = new NativeSearchQueryBuilder()
                    .withSuggestBuilder(suggestBuilder)
                    .build();
            
            return elasticsearchTemplate.suggest(searchQuery, ProductSearchDocument.class);
            */
        } catch (Exception e) {
            LOGGER.error("Error getting search suggestions for query {}: {}", query, e.getMessage(), e);
            return Collections.emptyList();
        }
    }
    
    /**
     * Get popular search terms from recent searches
     * 
     * @return List of popular search terms
     */
    public List<String> getPopularSearchTerms() {
        LOGGER.info("Getting popular search terms");
        
        // This would typically come from a search log or analytics system
        // For now, we'll return a static list of popular terms as a placeholder
        List<String> popularTerms = new ArrayList<>();
        popularTerms.add("laptop");
        popularTerms.add("smartphone");
        popularTerms.add("headphones");
        popularTerms.add("tablet");
        popularTerms.add("camera");
        popularTerms.add("gaming");
        popularTerms.add("watch");
        popularTerms.add("speaker");
        popularTerms.add("monitor");
        popularTerms.add("printer");
        
        return popularTerms;
    }
    
    /**
     * Reindex all products
     * This method should be called when the search index needs to be rebuilt.
     */
    public void reindexAllProducts() {
        LOGGER.info("Starting complete reindexing of all products");
        
        try {
            // First, delete the existing index
            if (elasticsearchTemplate.indexExists(ProductSearchDocument.class)) {
                LOGGER.info("Deleting existing product index");
                elasticsearchTemplate.deleteIndex(ProductSearchDocument.class);
            }
            
            // Create the index with mappings
            LOGGER.info("Creating product index with mappings");
            elasticsearchTemplate.createIndex(ProductSearchDocument.class);
            elasticsearchTemplate.putMapping(ProductSearchDocument.class);
            
            // TODO: Fetch products from repository and reindex them
            // This should be done in batches to avoid memory issues with large datasets
            
            LOGGER.info("Product reindexing completed successfully");
        } catch (Exception e) {
            LOGGER.error("Error reindexing products: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to reindex products", e);
        }
    }
    
    /**
     * Helper method to build a search query from SearchCriteriaDto
     * 
     * @param criteria The search criteria
     * @return The built search query
     */
    private SearchQuery buildSearchQuery(SearchCriteriaDto criteria) {
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();
        
        // Add query if provided
        if (!StringUtils.isEmpty(criteria.getQuery())) {
            boolQuery.must(QueryBuilders.multiMatchQuery(
                    criteria.getQuery(),
                    "name^3", "description", "brand", "categoryName"));
        }
        
        // Add filters
        if (!StringUtils.isEmpty(criteria.getCategoryId())) {
            boolQuery.filter(QueryBuilders.termQuery("categoryName", criteria.getCategoryId()));
        }
        
        if (!StringUtils.isEmpty(criteria.getBrand())) {
            boolQuery.filter(QueryBuilders.termQuery("brand", criteria.getBrand()));
        }
        
        // Build and return the query
        return new NativeSearchQueryBuilder()
                .withQuery(boolQuery)
                .withPageable(new PageRequest(criteria.getPage(), criteria.getSize()))
                .build();
    }
    
    /**
     * Private method to convert a list of ProductSearchDocument to a list of ProductDto
     * 
     * @param documents The list of search documents
     * @return The list of product DTOs
     */
    private List<ProductDto> convertToProductDtos(List<ProductSearchDocument> documents) {
        if (documents == null) {
            return Collections.emptyList();
        }
        
        List<ProductDto> dtos = new ArrayList<>(documents.size());
        for (ProductSearchDocument document : documents) {
            dtos.add(productMapper.toDto(document));
        }
        
        return dtos;
    }
}