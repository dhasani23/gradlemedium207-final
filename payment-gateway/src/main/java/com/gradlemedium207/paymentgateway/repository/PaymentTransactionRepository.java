package com.gradlemedium207.paymentgateway.repository;

import com.gradlemedium207.paymentgateway.enums.PaymentStatus;
import com.gradlemedium207.paymentgateway.model.PaymentTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

/**
 * Repository interface for PaymentTransaction entity operations with transaction history and reconciliation queries.
 * <p>
 * This repository provides data access methods for payment transaction records, including standard CRUD operations
 * inherited from JpaRepository as well as custom queries for retrieving transaction history,
 * filtering by transaction type, and supporting reconciliation workflows.
 * </p>
 */
@Repository
public interface PaymentTransactionRepository extends JpaRepository<PaymentTransaction, Long> {
    
    /**
     * Finds transactions for a specific payment.
     *
     * @param paymentId the payment ID to search for
     * @return list of transactions associated with the given payment ID
     */
    List<PaymentTransaction> findByPaymentId(Long paymentId);
    
    /**
     * Finds transactions by their type for a specific payment.
     *
     * @param paymentId the payment ID to search for
     * @param transactionType the type of transaction
     * @return list of transactions with the specified type for the given payment
     */
    List<PaymentTransaction> findByPaymentIdAndTransactionType(Long paymentId, String transactionType);
    
    /**
     * Finds transactions by status for a specific payment.
     *
     * @param paymentId the payment ID to search for
     * @param status the status to filter by
     * @return list of transactions with the specified status for the given payment
     */
    List<PaymentTransaction> findByPaymentIdAndStatus(Long paymentId, PaymentStatus status);
    
    /**
     * Finds the most recent transaction for a payment.
     *
     * @param paymentId the payment ID to search for
     * @return the most recent transaction for the payment
     */
    @Query("SELECT pt FROM PaymentTransaction pt WHERE pt.payment.id = :paymentId ORDER BY pt.transactionDate DESC")
    List<PaymentTransaction> findMostRecentTransactionByPaymentId(@Param("paymentId") Long paymentId);
    
    /**
     * Finds transactions by gateway transaction ID.
     *
     * @param gatewayTransactionId the gateway transaction ID
     * @return list of transactions with the given gateway transaction ID
     */
    List<PaymentTransaction> findByGatewayTransactionId(String gatewayTransactionId);
    
    /**
     * Finds transactions created within a specific date range.
     *
     * @param startDate the start date of the range
     * @param endDate the end date of the range
     * @return list of transactions created within the date range
     */
    @Query("SELECT pt FROM PaymentTransaction pt WHERE pt.transactionDate BETWEEN :startDate AND :endDate")
    List<PaymentTransaction> findTransactionsByDateRange(
            @Param("startDate") Date startDate, 
            @Param("endDate") Date endDate);
    
    /**
     * Counts the number of successful transactions by transaction type.
     *
     * @param transactionType the transaction type
     * @param status the successful status
     * @return the count of successful transactions of the given type
     */
    long countByTransactionTypeAndStatus(String transactionType, PaymentStatus status);
    
    /**
     * Finds transactions that need reconciliation (have discrepancies with payment gateway records).
     *
     * @param status the status to check for reconciliation
     * @param cutoffDate the date threshold for old transactions
     * @return list of transactions that need reconciliation
     */
    @Query("SELECT pt FROM PaymentTransaction pt WHERE pt.status = :status AND pt.transactionDate < :cutoffDate")
    List<PaymentTransaction> findTransactionsNeedingReconciliation(
            @Param("status") PaymentStatus status,
            @Param("cutoffDate") Date cutoffDate);
    
    /**
     * Finds all transactions for a payment ordered by transaction date.
     *
     * @param paymentId the payment ID to search for
     * @return list of transactions ordered by transaction date
     */
    @Query("SELECT pt FROM PaymentTransaction pt WHERE pt.payment.id = :paymentId ORDER BY pt.transactionDate ASC")
    List<PaymentTransaction> findTransactionHistoryByPaymentId(@Param("paymentId") Long paymentId);
    
    /**
     * Finds failed transactions that may need retry attempts.
     *
     * @param status the failure status
     * @param cutoffDate the date after which to consider failed transactions
     * @return list of failed transactions that may need retry attempts
     */
    @Query("SELECT pt FROM PaymentTransaction pt WHERE pt.status = :status AND pt.transactionDate > :cutoffDate")
    List<PaymentTransaction> findFailedTransactionsForRetry(
            @Param("status") PaymentStatus status,
            @Param("cutoffDate") Date cutoffDate);
    
    // TODO: Add query for aggregating transaction data by time period for reporting
    
    // TODO: Implement method to find duplicate transactions (same amount, gateway ID, close timestamps)
    
    // FIXME: Optimize query performance for large transaction history datasets
}