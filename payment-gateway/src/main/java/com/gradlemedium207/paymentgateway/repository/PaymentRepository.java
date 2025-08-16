package com.gradlemedium207.paymentgateway.repository;

import com.gradlemedium207.paymentgateway.enums.PaymentStatus;
import com.gradlemedium207.paymentgateway.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

/**
 * Repository interface for Payment entity operations with custom queries for payment history and analytics.
 * <p>
 * This repository provides data access methods for payment records, including standard CRUD operations
 * inherited from JpaRepository as well as custom queries for retrieving payment history,
 * generating analytics, and finding payments by various criteria.
 * </p>
 */
@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    
    /**
     * Finds a payment by its ID.
     *
     * @param id the payment ID
     * @return the payment entity if found, or null
     */
    default Payment findById(Long id) {
        return findOne(id);
    }
    
    /**
     * Finds payments associated with a specific order ID.
     *
     * @param orderId the order ID to search for
     * @return list of payments associated with the given order ID
     */
    List<Payment> findByOrderId(Long orderId);
    
    /**
     * Finds payments by their order reference string.
     * 
     * @param orderReference the order reference string
     * @return list of payments with matching order reference
     */
    List<Payment> findByOrderReference(String orderReference);
    
    /**
     * Finds payments by their current status.
     * 
     * @param status the payment status to search for
     * @return list of payments with the given status
     */
    List<Payment> findByStatus(PaymentStatus status);
    
    /**
     * Finds payments by gateway transaction ID.
     * 
     * @param gatewayTransactionId the gateway transaction ID
     * @return list of payments with the given gateway transaction ID
     */
    List<Payment> findByGatewayTransactionId(String gatewayTransactionId);
    
    /**
     * Finds payments created within a specific date range.
     * 
     * @param startDate the start date of the range
     * @param endDate the end date of the range
     * @return list of payments created within the date range
     */
    @Query("SELECT p FROM Payment p WHERE p.paymentDate BETWEEN :startDate AND :endDate")
    List<Payment> findPaymentsByDateRange(@Param("startDate") Date startDate, @Param("endDate") Date endDate);
    
    /**
     * Finds payments by status within a specific date range.
     * 
     * @param status the payment status
     * @param startDate the start date of the range
     * @param endDate the end date of the range
     * @return list of payments with specified status within the date range
     */
    @Query("SELECT p FROM Payment p WHERE p.status = :status AND p.paymentDate BETWEEN :startDate AND :endDate")
    List<Payment> findPaymentsByStatusAndDateRange(
            @Param("status") PaymentStatus status,
            @Param("startDate") Date startDate,
            @Param("endDate") Date endDate);
    
    /**
     * Counts the number of payments by status.
     * Useful for analytics dashboards.
     * 
     * @param status the payment status to count
     * @return the count of payments with the given status
     */
    long countByStatus(PaymentStatus status);
    
    /**
     * Finds payments that need reconciliation (have been in a pending state for too long).
     * 
     * @param cutoffDate the date threshold for determining old pending payments
     * @return list of payments that need reconciliation
     */
    @Query("SELECT p FROM Payment p WHERE p.status IN ('PENDING', 'AUTHORIZED') AND p.paymentDate < :cutoffDate")
    List<Payment> findPaymentsNeedingReconciliation(@Param("cutoffDate") Date cutoffDate);
    
    /**
     * Finds payments requiring follow-up (e.g., failed payments that might need customer contact).
     * 
     * @return list of payments requiring follow-up actions
     */
    @Query("SELECT p FROM Payment p WHERE p.status = 'FAILED' AND p.errorCode IS NOT NULL")
    List<Payment> findPaymentsRequiringFollowUp();
    
    // TODO: Add query for retrieving payment analytics by time period
    
    // TODO: Add query for finding payments by customer ID once customer association is added
    
    // FIXME: Optimize query performance for large payment history datasets
}