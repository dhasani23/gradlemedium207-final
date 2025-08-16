package com.gradlemedium207.productcatalog.repository;

import com.gradlemedium207.productcatalog.model.PricingRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * JPA repository for pricing rule data access operations.
 * 
 * This interface provides methods for retrieving pricing rules from the database
 * based on various criteria such as product ID, rule type, and validity period.
 * It extends JpaRepository to inherit standard CRUD operations.
 */
@Repository
public interface PricingRuleRepository extends JpaRepository<PricingRule, Long> {

    /**
     * Find pricing rules associated with a specific product ID.
     * 
     * @param productId The ID of the product
     * @return List of pricing rules associated with the product
     */
    List<PricingRule> findByProductId(Long productId);

    /**
     * Find active pricing rules associated with a specific product ID.
     * This method filters out inactive rules.
     * 
     * @param productId The ID of the product
     * @return List of active pricing rules associated with the product
     */
    List<PricingRule> findByProductIdAndIsActiveTrue(Long productId);

    /**
     * Find pricing rules by rule type (e.g., "DISCOUNT", "MARKUP", "BULK_DISCOUNT").
     * 
     * @param ruleType The type of the pricing rule
     * @return List of pricing rules of the specified type
     */
    List<PricingRule> findByRuleType(String ruleType);

    /**
     * Find pricing rules that are valid for a specific date.
     * A rule is valid if the given date falls within its validity period
     * (between validFrom and validTo).
     * 
     * @param currentDate The date to check for the start of validity (validFrom <= currentDate)
     * @param currentDate2 The same date to check for the end of validity (currentDate2 <= validTo)
     * @return List of pricing rules valid for the given date
     */
    List<PricingRule> findByValidFromLessThanEqualAndValidToGreaterThanEqual(
            LocalDateTime currentDate, 
            LocalDateTime currentDate2);
            
    /**
     * Find a pricing rule by its ID
     * 
     * @param id The ID of the pricing rule
     * @return The pricing rule with the specified ID or null if not found
     */
    PricingRule findById(Long id);
    
    /**
     * Check if a pricing rule with the given ID exists
     * 
     * @param id The ID of the pricing rule to check
     * @return true if a pricing rule with the given ID exists, false otherwise
     */
    boolean existsById(Long id);
    
    /**
     * Delete a pricing rule by its ID
     * 
     * @param id The ID of the pricing rule to delete
     */
    void deleteById(Long id);
}