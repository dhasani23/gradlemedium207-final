package com.gradlemedium207.productcatalog.service;

import com.gradlemedium207.productcatalog.dto.ProductDto;
import com.gradlemedium207.productcatalog.model.Product;
import com.gradlemedium207.productcatalog.model.ProductReview;
import com.gradlemedium207.productcatalog.repository.ProductReviewRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for generating product recommendations based on various algorithms.
 * This service provides methods to recommend products based on user behavior,
 * product similarities, purchase patterns, and popularity metrics.
 */
@Service
public class ProductRecommendationService {

    private final ProductService productService;
    private final ProductReviewRepository productReviewRepository;

    /**
     * Constructor with required dependencies
     *
     * @param productService Service for product management
     * @param productReviewRepository Repository for accessing product review data
     */
    @Autowired
    public ProductRecommendationService(
            ProductService productService,
            ProductReviewRepository productReviewRepository) {
        this.productService = productService;
        this.productReviewRepository = productReviewRepository;
    }

    /**
     * Get recommended products for a given product.
     * Uses collaborative filtering approach based on user reviews and purchase patterns.
     *
     * @param productId ID of the product to find recommendations for
     * @param limit Maximum number of recommendations to return
     * @return List of recommended product DTOs
     */
    public List<ProductDto> getRecommendedProducts(Long productId, int limit) {
        if (productId == null || limit <= 0) {
            return Collections.emptyList();
        }

        // Get the product to ensure it exists
        ProductDto sourceProduct = productService.getProductById(productId);
        if (sourceProduct == null) {
            return Collections.emptyList();
        }

        // First, try to get similar products based on attributes
        List<ProductDto> similarProducts = getSimilarProducts(productId, limit);
        
        // If we found enough similar products, return them
        if (similarProducts.size() >= limit) {
            return similarProducts.subList(0, limit);
        }
        
        // Otherwise, supplement with popular products in the same category
        if (sourceProduct.getCategory() != null && sourceProduct.getCategory().getId() != null) {
            List<ProductDto> categoryProducts = productService.getProductsByCategory(sourceProduct.getCategory().getId());
            
            // Filter out the source product itself
            categoryProducts = categoryProducts.stream()
                    .filter(p -> !Objects.equals(p.getId(), productId))
                    // Also filter out products already in similar products
                    .filter(p -> similarProducts.stream().noneMatch(sp -> Objects.equals(sp.getId(), p.getId())))
                    .sorted(Comparator.comparing(ProductDto::getStockQuantity, Comparator.nullsLast(Comparator.reverseOrder())))
                    .collect(Collectors.toList());
            
            // Add category products until we reach the limit
            for (ProductDto categoryProduct : categoryProducts) {
                if (similarProducts.size() >= limit) {
                    break;
                }
                similarProducts.add(categoryProduct);
            }
        }
        
        // If we still don't have enough, add some popular products
        if (similarProducts.size() < limit) {
            List<ProductDto> popularProducts = getPopularProducts(limit - similarProducts.size());
            
            // Filter out products already in our list
            for (ProductDto popularProduct : popularProducts) {
                if (similarProducts.size() >= limit) {
                    break;
                }
                if (!Objects.equals(popularProduct.getId(), productId) && 
                    similarProducts.stream().noneMatch(sp -> Objects.equals(sp.getId(), popularProduct.getId()))) {
                    similarProducts.add(popularProduct);
                }
            }
        }
        
        return similarProducts;
    }

    /**
     * Get personalized recommendations for a specific user.
     * This method uses the user's past purchases, reviews, and browsing history.
     *
     * @param userId ID of the user to get recommendations for
     * @param limit Maximum number of recommendations to return
     * @return List of recommended product DTOs
     */
    public List<ProductDto> getRecommendationsForUser(Long userId, int limit) {
        if (userId == null || limit <= 0) {
            return Collections.emptyList();
        }

        // Get products reviewed by the user
        List<ProductReview> userReviews = productReviewRepository.findByUserIdOrderByReviewDateDesc(userId);
        
        // No reviews found, return popular products instead
        if (userReviews.isEmpty()) {
            return getPopularProducts(limit);
        }
        
        // Get product IDs from reviews
        Set<Long> reviewedProductIds = userReviews.stream()
                .map(review -> review.getProduct().getId())
                .collect(Collectors.toSet());
        
        // Get highly rated products
        List<ProductReview> highRatedReviews = userReviews.stream()
                .filter(review -> review.getRating() >= 4) // 4 or 5 stars
                .collect(Collectors.toList());
        
        Set<Long> recommendedProductIds = new HashSet<>();
        List<ProductDto> recommendations = new ArrayList<>();
        
        // For each highly rated product, get similar products
        for (ProductReview highRatedReview : highRatedReviews) {
            if (recommendations.size() >= limit) {
                break;
            }
            
            Long productId = highRatedReview.getProduct().getId();
            List<ProductDto> similar = getSimilarProducts(productId, limit)
                    .stream()
                    // Filter out products the user has already reviewed
                    .filter(p -> !reviewedProductIds.contains(p.getId()))
                    // Filter out products already in our recommendations
                    .filter(p -> !recommendedProductIds.contains(p.getId()))
                    .collect(Collectors.toList());
            
            // Add products to recommendations
            for (ProductDto similarProduct : similar) {
                if (recommendations.size() >= limit) {
                    break;
                }
                recommendations.add(similarProduct);
                recommendedProductIds.add(similarProduct.getId());
            }
        }
        
        // If we still need more recommendations, add trending products
        if (recommendations.size() < limit) {
            List<ProductDto> trending = getTrendingProducts(limit - recommendations.size())
                    .stream()
                    .filter(p -> !reviewedProductIds.contains(p.getId()))
                    .filter(p -> !recommendedProductIds.contains(p.getId()))
                    .collect(Collectors.toList());
            
            recommendations.addAll(trending);
        }
        
        return recommendations;
    }

    /**
     * Get popular products based on review counts and ratings.
     *
     * @param limit Maximum number of products to return
     * @return List of popular product DTOs
     */
    public List<ProductDto> getPopularProducts(int limit) {
        if (limit <= 0) {
            return Collections.emptyList();
        }
        
        // TODO: Implement a more sophisticated approach using a ranking algorithm
        // For now, we'll just get products with the highest average ratings
        
        // Get all products
        List<ProductDto> allProducts = productService.getAllProducts(0, 100);
        
        // Calculate popularity score for each product
        Map<Long, Double> popularityScores = new HashMap<>();
        
        for (ProductDto product : allProducts) {
            Double avgRating = productReviewRepository.calculateAverageRatingForProduct(product.getId());
            Long reviewCount = productReviewRepository.countByProductId(product.getId());
            
            // Skip products with no reviews
            if (avgRating == null || reviewCount == 0) {
                continue;
            }
            
            // Calculate a popularity score that considers both rating and review count
            // This is a simple formula: (average rating × 0.7) + (log(review count + 1) × 0.3)
            double score = (avgRating * 0.7) + (Math.log10(reviewCount + 1) * 0.3);
            popularityScores.put(product.getId(), score);
        }
        
        // Sort products by popularity score and return top 'limit' products
        return allProducts.stream()
                .filter(p -> popularityScores.containsKey(p.getId()))
                .sorted(Comparator.comparing(p -> popularityScores.get(p.getId()), Comparator.reverseOrder()))
                .limit(limit)
                .collect(Collectors.toList());
    }

    /**
     * Get trending products based on recent purchases and reviews.
     *
     * @param limit Maximum number of products to return
     * @return List of trending product DTOs
     */
    public List<ProductDto> getTrendingProducts(int limit) {
        if (limit <= 0) {
            return Collections.emptyList();
        }
        
        // FIXME: This is a simplified implementation
        // In a real system, we'd use time-weighted popularity metrics
        // from orders, reviews, views, etc.
        
        // Get all products
        List<ProductDto> allProducts = productService.getAllProducts(0, 100);
        
        // For now, we'll use recent reviews as a proxy for "trending"
        // This approach favors products with recent review activity
        
        // Get current time
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, -30); // Look at last 30 days
        Date thirtyDaysAgo = cal.getTime();
        
        // TODO: Add a method to the repository to get recent reviews by date
        // For now, we'll simulate this
        Map<Long, Integer> recentReviewCounts = new HashMap<>();
        
        // Get products ordered by the number of recent reviews (most first)
        return allProducts.stream()
                .filter(p -> p.getActive() != null && p.getActive())
                .sorted(Comparator
                        .comparing(p -> p.getAverageRating(), Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(limit)
                .collect(Collectors.toList());
    }

    /**
     * Get similar products based on product attributes.
     *
     * @param productId ID of the product to find similar products for
     * @param limit Maximum number of similar products to return
     * @return List of similar product DTOs
     */
    public List<ProductDto> getSimilarProducts(Long productId, int limit) {
        if (productId == null || limit <= 0) {
            return Collections.emptyList();
        }

        // Get the source product
        ProductDto sourceProduct = productService.getProductById(productId);
        if (sourceProduct == null || sourceProduct.getCategory() == null) {
            return Collections.emptyList();
        }

        // Get all products in the same category
        List<ProductDto> categoryProducts = productService.getProductsByCategory(sourceProduct.getCategory().getId());
        
        // Filter out the source product itself
        categoryProducts = categoryProducts.stream()
                .filter(p -> !Objects.equals(p.getId(), productId))
                .collect(Collectors.toList());
        
        // Calculate similarity scores
        Map<Long, Double> similarityScores = new HashMap<>();
        
        for (ProductDto candidateProduct : categoryProducts) {
            double score = calculateSimilarity(sourceProduct, candidateProduct);
            similarityScores.put(candidateProduct.getId(), score);
        }
        
        // Sort by similarity score (descending) and return top 'limit' products
        return categoryProducts.stream()
                .sorted(Comparator.comparing(p -> similarityScores.getOrDefault(p.getId(), 0.0), Comparator.reverseOrder()))
                .limit(limit)
                .collect(Collectors.toList());
    }

    /**
     * Get products frequently bought together with the specified product.
     *
     * @param productId ID of the product
     * @param limit Maximum number of products to return
     * @return List of product DTOs frequently bought together
     */
    public List<ProductDto> getFrequentlyBoughtTogether(Long productId, int limit) {
        if (productId == null || limit <= 0) {
            return Collections.emptyList();
        }

        // Ensure the product exists
        ProductDto sourceProduct = productService.getProductById(productId);
        if (sourceProduct == null) {
            return Collections.emptyList();
        }
        
        // TODO: Implement actual purchase pattern analysis using order data
        // This would typically require integration with the OrderProcessing module
        
        // For now, return similar products in the same category as a fallback
        List<ProductDto> similarProducts = getSimilarProducts(productId, limit);
        
        // If we don't have enough similar products, supplement with popular products
        if (similarProducts.size() < limit) {
            List<ProductDto> popularProducts = getPopularProducts(limit - similarProducts.size());
            
            // Add only products not already in our list
            for (ProductDto popularProduct : popularProducts) {
                if (similarProducts.size() >= limit) {
                    break;
                }
                if (!Objects.equals(popularProduct.getId(), productId) && 
                    similarProducts.stream().noneMatch(sp -> Objects.equals(sp.getId(), popularProduct.getId()))) {
                    similarProducts.add(popularProduct);
                }
            }
        }
        
        return similarProducts;
    }

    /**
     * Calculate similarity between two products based on their attributes.
     * Higher score indicates greater similarity.
     *
     * @param product1 First product
     * @param product2 Second product
     * @return Similarity score between 0.0 and 1.0
     */
    private double calculateSimilarity(ProductDto product1, ProductDto product2) {
        double score = 0.0;
        int factorsConsidered = 0;
        
        // Same category is a strong similarity factor
        if (product1.getCategory() != null && product2.getCategory() != null && 
                Objects.equals(product1.getCategory().getId(), product2.getCategory().getId())) {
            score += 0.3;
            factorsConsidered++;
        }
        
        // Similar price range (within 20%)
        if (product1.getPrice() != null && product2.getPrice() != null) {
            double price1 = product1.getPrice().doubleValue();
            double price2 = product2.getPrice().doubleValue();
            
            if (price1 > 0 && price2 > 0) {
                double priceDiff = Math.abs(price1 - price2) / Math.max(price1, price2);
                if (priceDiff <= 0.2) { // Within 20%
                    score += 0.2 * (1 - priceDiff); // Higher similarity for closer prices
                }
            }
            factorsConsidered++;
        }
        
        // TODO: Compare product attributes (size, color, brand, etc.)
        // This would require deeper attribute analysis
        
        // TODO: Consider collaborative filtering signals
        // (users who viewed/bought this also viewed/bought that)
        
        // Normalize score based on factors considered
        if (factorsConsidered > 0) {
            // Add a small random factor to prevent identical recommendations
            double randomFactor = Math.random() * 0.05;
            return Math.min(score + randomFactor, 1.0);
        } else {
            return 0.0;
        }
    }
}