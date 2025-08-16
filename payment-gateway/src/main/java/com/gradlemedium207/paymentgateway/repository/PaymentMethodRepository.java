package com.gradlemedium207.paymentgateway.repository;

import com.gradlemedium207.paymentgateway.model.PaymentMethod;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Date;

/**
 * Repository interface for PaymentMethod entity operations with user-specific payment method queries.
 * <p>
 * This repository provides data access methods for payment method records, including standard CRUD operations
 * inherited from JpaRepository as well as custom queries for retrieving user-specific payment methods,
 * filtering by active status, and payment method type.
 * </p>
 */
@Repository
public interface PaymentMethodRepository extends JpaRepository<PaymentMethod, Long> {
    
    /**
     * Finds a payment method by its ID.
     *
     * @param id the payment method ID
     * @return the payment method entity if found, or null
     */
    default PaymentMethod findById(Long id) {
        return findOne(id);
    }
    
    /**
     * Saves all given entities.
     *
     * @param entities the entities to save
     * @return the saved entities
     */
    default <S extends PaymentMethod> List<S> saveAll(Iterable<S> entities) {
        // In Spring Data JPA 1.x, we need to use save() instead of saveAll()
        List<S> result = new java.util.ArrayList<>();
        for (S entity : entities) {
            result.add(save(entity));
        }
        return result;
    }
    
    /**
     * Finds active payment methods for a specific user.
     *
     * @param userId the user ID to search for
     * @return list of active payment methods associated with the given user ID
     */
    List<PaymentMethod> findByUserIdAndIsActiveTrue(Long userId);
    
    /**
     * Finds all payment methods for a specific user regardless of active status.
     *
     * @param userId the user ID to search for
     * @return list of all payment methods associated with the given user ID
     */
    List<PaymentMethod> findByUserId(Long userId);
    
    /**
     * Finds payment methods by type for a specific user.
     * 
     * @param userId the user ID to search for
     * @param type the payment method type
     * @return list of payment methods with the specified type for the given user
     */
    @Query("SELECT pm FROM PaymentMethod pm WHERE pm.userId = :userId AND pm.type = :type AND pm.isActive = true")
    List<PaymentMethod> findActivePaymentMethodsByUserIdAndType(
            @Param("userId") Long userId, 
            @Param("type") String type);
    
    /**
     * Finds the default payment method for a user.
     * 
     * @param userId the user ID to search for
     * @return the user's default payment method or null if none is set as default
     */
    @Query("SELECT pm FROM PaymentMethod pm WHERE pm.userId = :userId AND pm.isDefault = true AND pm.isActive = true")
    PaymentMethod findDefaultPaymentMethodForUser(@Param("userId") Long userId);
    
    /**
     * Counts the number of active payment methods for a user.
     * 
     * @param userId the user ID to count payment methods for
     * @return the count of active payment methods for the given user
     */
    long countByUserIdAndIsActiveTrue(Long userId);
    
    /**
     * Finds payment methods that are expiring soon.
     * 
     * @param expiryDate the date threshold for expiration
     * @return list of payment methods expiring before the given date
     */
    @Query("SELECT pm FROM PaymentMethod pm WHERE pm.isActive = true AND pm.expiryDate < :expiryDate")
    List<PaymentMethod> findPaymentMethodsExpiringSoon(@Param("expiryDate") Date expiryDate);
    
    /**
     * Finds recently added payment methods for a specific user.
     * 
     * @param userId the user ID to search for
     * @param sinceDate the date after which payment methods were added
     * @return list of payment methods added after the specified date for the given user
     */
    @Query("SELECT pm FROM PaymentMethod pm WHERE pm.userId = :userId AND pm.createdDate > :sinceDate")
    List<PaymentMethod> findRecentlyAddedPaymentMethodsForUser(
            @Param("userId") Long userId, 
            @Param("sinceDate") Date sinceDate);
    
    // TODO: Add method to find payment methods that need to be re-validated with the payment gateway
    
    // TODO: Add method to search payment methods by partial card number (last 4 digits) with proper security controls
    
    // FIXME: Consider adding caching for frequently accessed payment methods to improve performance
}