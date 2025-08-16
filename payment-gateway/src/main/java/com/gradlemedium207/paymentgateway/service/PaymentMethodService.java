package com.gradlemedium207.paymentgateway.service;

import com.gradlemedium207.paymentgateway.model.PaymentMethod;
import com.gradlemedium207.paymentgateway.repository.PaymentMethodRepository;
import com.gradlemedium207.paymentgateway.enums.PaymentMethodType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 * Service for managing user payment methods including secure storage, validation, and retrieval.
 * <p>
 * This service handles the business logic for payment methods, including:
 * - Adding new payment methods
 * - Updating existing payment methods
 * - Validating payment method data
 * - Securely storing payment information
 * - Retrieving payment methods for users
 * </p>
 */
@Service
public class PaymentMethodService {
    
    private static final Logger log = LoggerFactory.getLogger(PaymentMethodService.class);
    
    private final PaymentMethodRepository paymentMethodRepository;
    private final EncryptionService encryptionService;
    
    /**
     * Constructor-based dependency injection.
     *
     * @param paymentMethodRepository Repository for payment method operations
     * @param encryptionService Service for encrypting/decrypting sensitive data
     */
    @Autowired
    public PaymentMethodService(
            PaymentMethodRepository paymentMethodRepository,
            EncryptionService encryptionService) {
        this.paymentMethodRepository = paymentMethodRepository;
        this.encryptionService = encryptionService;
    }
    
    /**
     * Adds a new payment method for a user.
     * <p>
     * This method creates a new payment method record associated with the specified user.
     * The payment method data is encrypted before storage for security purposes.
     * </p>
     *
     * @param userId The ID of the user to add the payment method for
     * @return The newly created PaymentMethod entity
     * @throws IllegalArgumentException if userId is null or invalid
     */
    @Transactional
    public PaymentMethod addPaymentMethod(Long userId) {
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("Invalid user ID provided");
        }
        
        log.info("Adding new payment method for user ID: {}", userId);
        
        // Create new payment method instance
        PaymentMethod paymentMethod = new PaymentMethod();
        
        // Set basic properties
        paymentMethod.setUserId(userId);
        paymentMethod.setIsActive(true);
        paymentMethod.setIsDefault(false);
        
        // TODO: Set payment method details based on the payment method type
        // TODO: Encrypt sensitive payment method information before storage
        
        // Check if this is the first payment method for the user
        long paymentMethodCount = paymentMethodRepository.countByUserIdAndIsActiveTrue(userId);
        if (paymentMethodCount == 0) {
            log.info("Setting as default payment method for user ID: {}", userId);
            paymentMethod.setIsDefault(true);
        }
        
        // Save and return the new payment method
        PaymentMethod savedPaymentMethod = paymentMethodRepository.save(paymentMethod);
        log.info("Successfully added payment method ID: {} for user ID: {}", 
                savedPaymentMethod.getId(), userId);
                
        return savedPaymentMethod;
    }
    
    /**
     * Retrieves all active payment methods for a specific user.
     *
     * @param userId The ID of the user
     * @return List of active payment methods for the user
     */
    public List<PaymentMethod> getActivePaymentMethods(Long userId) {
        log.debug("Retrieving active payment methods for user ID: {}", userId);
        return paymentMethodRepository.findByUserIdAndIsActiveTrue(userId);
    }
    
    /**
     * Retrieves the default payment method for a user.
     *
     * @param userId The ID of the user
     * @return The default payment method or empty Optional if none exists
     */
    public Optional<PaymentMethod> getDefaultPaymentMethod(Long userId) {
        log.debug("Retrieving default payment method for user ID: {}", userId);
        return Optional.ofNullable(paymentMethodRepository.findDefaultPaymentMethodForUser(userId));
    }
    
    /**
     * Sets a payment method as the default for a user.
     * This will remove the default flag from any other payment methods.
     *
     * @param userId The ID of the user
     * @param paymentMethodId The ID of the payment method to set as default
     * @return The updated payment method
     * @throws IllegalArgumentException if the payment method doesn't exist or belong to the user
     */
    @Transactional
    public PaymentMethod setDefaultPaymentMethod(Long userId, Long paymentMethodId) {
        log.info("Setting payment method ID: {} as default for user ID: {}", paymentMethodId, userId);
        
        // Get all user's payment methods
        List<PaymentMethod> userPaymentMethods = paymentMethodRepository.findByUserId(userId);
        
        // Find the specified payment method
        PaymentMethod targetPaymentMethod = null;
        for (PaymentMethod pm : userPaymentMethods) {
            if (pm.getId().equals(paymentMethodId)) {
                targetPaymentMethod = pm;
                break;
            }
        }
        
        if (targetPaymentMethod == null) {
            throw new IllegalArgumentException(
                    "Payment method ID: " + paymentMethodId + " not found for user ID: " + userId);
        }
        
        // Remove default flag from all payment methods
        userPaymentMethods.forEach(pm -> pm.setIsDefault(false));
        
        // Set the target payment method as default
        targetPaymentMethod.setIsDefault(true);
        
        // Save all payment methods
        paymentMethodRepository.saveAll(userPaymentMethods);
        
        log.info("Successfully set payment method ID: {} as default for user ID: {}", 
                paymentMethodId, userId);
                
        return targetPaymentMethod;
    }
    
    /**
     * Deactivates a payment method for a user.
     *
     * @param userId The ID of the user
     * @param paymentMethodId The ID of the payment method to deactivate
     * @throws IllegalArgumentException if the payment method doesn't exist or belong to the user
     */
    @Transactional
    public void deactivatePaymentMethod(Long userId, Long paymentMethodId) {
        log.info("Deactivating payment method ID: {} for user ID: {}", paymentMethodId, userId);
        
        PaymentMethod paymentMethod = paymentMethodRepository.findById(paymentMethodId);
        if (paymentMethod == null) {
            throw new IllegalArgumentException("Payment method not found");
        }
                
        // Verify the payment method belongs to the specified user
        if (!paymentMethod.getUserId().equals(userId)) {
            throw new IllegalArgumentException("Payment method does not belong to the specified user");
        }
        
        // Deactivate the payment method
        paymentMethod.setIsActive(false);
        
        // If this was the default payment method, find another to make default
        if (paymentMethod.getIsDefault()) {
            paymentMethod.setIsDefault(false);
            
            // Find another active payment method to make default
            paymentMethodRepository.findByUserIdAndIsActiveTrue(userId).stream()
                    .findFirst()
                    .ifPresent(pm -> {
                        pm.setIsDefault(true);
                        paymentMethodRepository.save(pm);
                        log.info("Set payment method ID: {} as new default for user ID: {}", 
                                pm.getId(), userId);
                    });
        }
        
        paymentMethodRepository.save(paymentMethod);
        log.info("Successfully deactivated payment method ID: {} for user ID: {}", 
                paymentMethodId, userId);
    }
    
    /**
     * Validates a payment method with the appropriate payment gateway.
     *
     * @param paymentMethodId The ID of the payment method to validate
     * @return true if validation succeeds, false otherwise
     */
    public boolean validatePaymentMethod(Long paymentMethodId) {
        log.info("Validating payment method ID: {}", paymentMethodId);
        
        // TODO: Implement validation logic with appropriate payment gateway
        // This would typically involve a call to a payment processor API
        
        // FIXME: This is a placeholder implementation
        return true;
    }
    
    /**
     * Finds payment methods that are expiring soon.
     *
     * @param daysThreshold Number of days in the future to consider "soon"
     * @return List of payment methods expiring within the threshold
     */
    public List<PaymentMethod> findPaymentMethodsExpiringSoon(int daysThreshold) {
        // Calculate the expiration threshold date
        Date expiryThreshold = new Date();
        // Add daysThreshold days to current date
        expiryThreshold.setTime(expiryThreshold.getTime() + (daysThreshold * 86400000L));
        
        return paymentMethodRepository.findPaymentMethodsExpiringSoon(expiryThreshold);
    }
    
    /**
     * Updates payment method details.
     * 
     * @param paymentMethodId The ID of the payment method to update
     * @param updatedDetails The updated payment method details
     * @return The updated payment method
     * @throws IllegalArgumentException if the payment method doesn't exist
     */
    @Transactional
    public PaymentMethod updatePaymentMethodDetails(Long paymentMethodId, PaymentMethod updatedDetails) {
        log.info("Updating payment method ID: {}", paymentMethodId);
        
        PaymentMethod existingPaymentMethod = paymentMethodRepository.findById(paymentMethodId);
        if (existingPaymentMethod == null) {
            throw new IllegalArgumentException("Payment method not found");
        }
                
        // Update fields with non-null values from updatedDetails
        // TODO: Implement proper field updating logic
        // TODO: Re-encrypt any updated sensitive information
        
        return paymentMethodRepository.save(existingPaymentMethod);
    }
    
    // TODO: Add method to handle tokenized payment methods from payment providers
    
    // TODO: Add method for securely retrieving decrypted payment method details when needed
    
    // FIXME: Consider implementing caching for frequently accessed payment methods
    
    // FIXME: Implement proper error handling for payment gateway communication failures
}