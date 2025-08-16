package com.gradlemedium207.paymentgateway.repository;

import com.gradlemedium207.paymentgateway.enums.PaymentGatewayType;
import com.gradlemedium207.paymentgateway.model.PaymentGatewayConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for PaymentGatewayConfig entity operations.
 * This repository provides database access methods for managing payment gateway configurations.
 * It extends JpaRepository to leverage Spring Data JPA capabilities for common CRUD operations.
 * 
 * The repository includes custom queries for retrieving active gateway configurations
 * and finding configurations based on gateway type.
 */
@Repository
public interface PaymentGatewayConfigRepository extends JpaRepository<PaymentGatewayConfig, Long> {

    /**
     * Finds an active configuration for a specific payment gateway type.
     * This method is crucial for retrieving the appropriate configuration
     * when processing payments through a particular gateway.
     *
     * @param gatewayType the payment gateway type (e.g., STRIPE, PAYPAL, SQUARE)
     * @return an Optional containing the active configuration if found, empty otherwise
     */
    @Query("SELECT c FROM PaymentGatewayConfig c WHERE c.gatewayType = :#{#gatewayType.name()} AND c.isActive = true")
    Optional<PaymentGatewayConfig> findByGatewayTypeAndIsActiveTrue(@Param("gatewayType") PaymentGatewayType gatewayType);
    
    /**
     * Finds all configurations for a specific payment gateway type.
     *
     * @param gatewayType the payment gateway type as string
     * @return a list of configurations for the specified gateway type
     */
    List<PaymentGatewayConfig> findByGatewayType(String gatewayType);
    
    /**
     * Finds all active configurations.
     *
     * @return a list of all active payment gateway configurations
     */
    List<PaymentGatewayConfig> findByIsActiveTrue();
    
    /**
     * Finds configurations based on gateway name and active status.
     *
     * @param gatewayName the name of the payment gateway
     * @param isActive the active status flag
     * @return a list of configurations matching the criteria
     */
    List<PaymentGatewayConfig> findByGatewayNameAndIsActive(String gatewayName, Boolean isActive);
    
    /**
     * Finds a configuration by merchant ID.
     * This is useful when looking up configurations based on webhook notifications.
     *
     * @param merchantId the merchant identifier
     * @return an Optional containing the configuration if found, empty otherwise
     */
    Optional<PaymentGatewayConfig> findByMerchantId(String merchantId);
    
    /**
     * Checks if there is at least one active configuration for a specific gateway type.
     * This method is useful for quickly verifying if a particular gateway is available.
     *
     * @param gatewayType the payment gateway type
     * @return true if an active configuration exists, false otherwise
     */
    @Query("SELECT CASE WHEN COUNT(c) > 0 THEN true ELSE false END FROM PaymentGatewayConfig c " +
           "WHERE c.gatewayType = :#{#gatewayType.name()} AND c.isActive = true")
    boolean existsByGatewayTypeAndIsActiveTrue(@Param("gatewayType") PaymentGatewayType gatewayType);
}