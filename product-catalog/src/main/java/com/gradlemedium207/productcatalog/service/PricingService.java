package com.gradlemedium207.productcatalog.service;

import com.gradlemedium207.productcatalog.model.PricingRule;
import com.gradlemedium207.productcatalog.model.Product;
import com.gradlemedium207.productcatalog.repository.PricingRuleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityNotFoundException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for product pricing strategies and calculations.
 * This service provides functionality for managing pricing rules and calculating
 * product prices based on various pricing strategies.
 */
@Service
public class PricingService {

    private static final Logger logger = LoggerFactory.getLogger(PricingService.class);

    private final PricingRuleRepository pricingRuleRepository;

    /**
     * Constructor with dependency injection
     *
     * @param pricingRuleRepository Repository for pricing rule operations
     */
    @Autowired
    public PricingService(PricingRuleRepository pricingRuleRepository) {
        this.pricingRuleRepository = pricingRuleRepository;
    }

    /**
     * Calculate price for a product with quantity by applying applicable pricing rules
     *
     * @param productId Product ID
     * @param quantity Product quantity
     * @return Calculated price after applying pricing rules
     * @throws EntityNotFoundException if the product doesn't have a base price configured
     */
    @Transactional(readOnly = true)
    public BigDecimal calculatePrice(Long productId, Integer quantity) {
        logger.debug("Calculating price for product ID: {} with quantity: {}", productId, quantity);
        
        // Get applicable pricing rules
        List<PricingRule> applicableRules = getApplicablePricingRules(productId, quantity);
        
        // Find the product's base price (this would typically be stored in the Product entity)
        // FIXME: This implementation assumes the product's base price is available through a pricing rule
        //        with rule type "BASE_PRICE". In a real system, this should be retrieved from the Product entity.
        BigDecimal basePrice = applicableRules.stream()
            .filter(rule -> "BASE_PRICE".equals(rule.getRuleType()))
            .findFirst()
            .map(rule -> rule.getDiscountAmount())  // Using discountAmount field to store the base price
            .orElseThrow(() -> new EntityNotFoundException("Base price not configured for product: " + productId));
        
        BigDecimal finalPrice = basePrice;
        
        // Apply each applicable pricing rule in order (excluding BASE_PRICE type)
        for (PricingRule rule : applicableRules.stream()
                .filter(r -> !"BASE_PRICE".equals(r.getRuleType()))
                .collect(Collectors.toList())) {
            finalPrice = rule.calculateDiscountedPrice(finalPrice, quantity);
        }
        
        // Calculate total price based on quantity
        BigDecimal totalPrice = finalPrice.multiply(new BigDecimal(quantity));
        
        logger.debug("Calculated price for product ID: {} with quantity: {} is: {}", productId, quantity, totalPrice);
        return totalPrice;
    }

    /**
     * Get applicable pricing rules for a product
     *
     * @param productId Product ID
     * @param quantity Product quantity
     * @return List of applicable pricing rules
     */
    @Transactional(readOnly = true)
    public List<PricingRule> getApplicablePricingRules(Long productId, Integer quantity) {
        logger.debug("Getting applicable pricing rules for product ID: {} with quantity: {}", productId, quantity);
        
        List<PricingRule> allRules = pricingRuleRepository.findByProductId(productId);
        
        if (allRules.isEmpty()) {
            logger.warn("No pricing rules found for product ID: {}", productId);
            return new ArrayList<>();
        }
        
        LocalDateTime now = LocalDateTime.now();
        
        // Filter rules that are:
        // 1. Active
        // 2. Within their validity period
        // 3. Applicable to the specified quantity
        List<PricingRule> applicableRules = allRules.stream()
            .filter(PricingRule::getIsActive)  // Active rules only
            .filter(rule -> (rule.getValidFrom() == null || !now.isBefore(rule.getValidFrom())))  // Valid from check
            .filter(rule -> (rule.getValidTo() == null || !now.isAfter(rule.getValidTo())))       // Valid to check
            .filter(rule -> (rule.getMinimumQuantity() == null || quantity >= rule.getMinimumQuantity()))  // Minimum quantity check
            .sorted(Comparator.comparing(rule -> {
                // Sort by rule type - BASE_PRICE first, then by rule name
                return "BASE_PRICE".equals(rule.getRuleType()) ? "0" : "1" + rule.getRuleName();
            }))
            .collect(Collectors.toList());
        
        logger.debug("Found {} applicable pricing rules for product ID: {}", applicableRules.size(), productId);
        return applicableRules;
    }

    /**
     * Create a new pricing rule
     *
     * @param pricingRule Pricing rule to create
     * @return Created pricing rule
     */
    @Transactional
    public PricingRule createPricingRule(PricingRule pricingRule) {
        logger.debug("Creating new pricing rule: {}", pricingRule.getRuleName());
        validatePricingRule(pricingRule);
        
        // If rule doesn't have validFrom date, set it to now
        if (pricingRule.getValidFrom() == null) {
            pricingRule.setValidFrom(LocalDateTime.now());
        }
        
        // Ensure the rule is active by default
        if (pricingRule.getIsActive() == null) {
            pricingRule.setIsActive(true);
        }
        
        return pricingRuleRepository.save(pricingRule);
    }

    /**
     * Update an existing pricing rule
     *
     * @param ruleId Rule ID
     * @param pricingRule Updated pricing rule data
     * @return Updated pricing rule
     * @throws EntityNotFoundException if pricing rule not found
     */
    @Transactional
    public PricingRule updatePricingRule(Long ruleId, PricingRule pricingRule) {
        logger.debug("Updating pricing rule with ID: {}", ruleId);
        
        // Find existing pricing rule
        PricingRule existingRule = pricingRuleRepository.findById(ruleId);
        if (existingRule == null) {
            throw new EntityNotFoundException("Pricing rule not found with ID: " + ruleId);
        }
        
        // Validate the updated rule
        validatePricingRule(pricingRule);
        
        // Update fields
        existingRule.setRuleName(pricingRule.getRuleName());
        existingRule.setRuleType(pricingRule.getRuleType());
        existingRule.setDiscountPercentage(pricingRule.getDiscountPercentage());
        existingRule.setDiscountAmount(pricingRule.getDiscountAmount());
        existingRule.setMinimumQuantity(pricingRule.getMinimumQuantity());
        existingRule.setValidFrom(pricingRule.getValidFrom());
        existingRule.setValidTo(pricingRule.getValidTo());
        existingRule.setIsActive(pricingRule.getIsActive());
        
        // Don't update product association if not provided
        if (pricingRule.getProduct() != null) {
            existingRule.setProduct(pricingRule.getProduct());
        }
        
        return pricingRuleRepository.save(existingRule);
    }

    /**
     * Delete a pricing rule
     *
     * @param ruleId Rule ID to delete
     * @throws EntityNotFoundException if pricing rule not found
     */
    @Transactional
    public void deletePricingRule(Long ruleId) {
        logger.debug("Deleting pricing rule with ID: {}", ruleId);
        
        // Check if rule exists
        if (!pricingRuleRepository.existsById(ruleId)) {
            throw new EntityNotFoundException("Pricing rule not found with ID: " + ruleId);
        }
        
        pricingRuleRepository.deleteById(ruleId);
        logger.info("Pricing rule with ID: {} deleted successfully", ruleId);
    }

    /**
     * Activate a pricing rule
     *
     * @param ruleId Rule ID to activate
     * @return Activated pricing rule
     * @throws EntityNotFoundException if pricing rule not found
     */
    @Transactional
    public void activatePricingRule(Long ruleId) {
        logger.debug("Activating pricing rule with ID: {}", ruleId);
        
        // Find existing pricing rule
        PricingRule existingRule = pricingRuleRepository.findById(ruleId);
        if (existingRule == null) {
            throw new EntityNotFoundException("Pricing rule not found with ID: " + ruleId);
        }
        
        existingRule.setIsActive(true);
        pricingRuleRepository.save(existingRule);
        logger.info("Pricing rule with ID: {} activated successfully", ruleId);
    }

    /**
     * Deactivate a pricing rule
     *
     * @param ruleId Rule ID to deactivate
     * @return Deactivated pricing rule
     * @throws EntityNotFoundException if pricing rule not found
     */
    @Transactional
    public void deactivatePricingRule(Long ruleId) {
        logger.debug("Deactivating pricing rule with ID: {}", ruleId);
        
        // Find existing pricing rule
        PricingRule existingRule = pricingRuleRepository.findById(ruleId);
        if (existingRule == null) {
            throw new EntityNotFoundException("Pricing rule not found with ID: " + ruleId);
        }
        
        existingRule.setIsActive(false);
        pricingRuleRepository.save(existingRule);
        logger.info("Pricing rule with ID: {} deactivated successfully", ruleId);
    }
    
    /**
     * Validate pricing rule data
     * 
     * @param pricingRule Pricing rule to validate
     * @throws IllegalArgumentException if validation fails
     */
    private void validatePricingRule(PricingRule pricingRule) {
        if (pricingRule.getProduct() == null) {
            throw new IllegalArgumentException("Product must be specified for pricing rule");
        }
        
        if (pricingRule.getRuleName() == null || pricingRule.getRuleName().trim().isEmpty()) {
            throw new IllegalArgumentException("Rule name must be specified");
        }
        
        if (pricingRule.getRuleType() == null || pricingRule.getRuleType().trim().isEmpty()) {
            throw new IllegalArgumentException("Rule type must be specified");
        }
        
        // Validate discount percentage is between 0 and 100 if specified
        if (pricingRule.getDiscountPercentage() != null && 
            (pricingRule.getDiscountPercentage().compareTo(BigDecimal.ZERO) < 0 ||
             pricingRule.getDiscountPercentage().compareTo(new BigDecimal("100")) > 0)) {
            throw new IllegalArgumentException("Discount percentage must be between 0 and 100");
        }
        
        // Validate discount amount is not negative if specified
        if (pricingRule.getDiscountAmount() != null && 
            pricingRule.getDiscountAmount().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Discount amount cannot be negative");
        }
        
        // Validate validity period if both dates are specified
        if (pricingRule.getValidFrom() != null && pricingRule.getValidTo() != null &&
            pricingRule.getValidFrom().isAfter(pricingRule.getValidTo())) {
            throw new IllegalArgumentException("Valid from date must be before valid to date");
        }
        
        // Validate minimum quantity is positive if specified
        if (pricingRule.getMinimumQuantity() != null && pricingRule.getMinimumQuantity() <= 0) {
            throw new IllegalArgumentException("Minimum quantity must be positive");
        }
        
        // TODO: Add more validation rules based on rule type
    }
}