package com.gradlemedium207.paymentgateway.repository;

import com.gradlemedium207.paymentgateway.model.PaymentAuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository interface for PaymentAuditLog entity operations with audit trail and compliance queries.
 * This repository provides methods for retrieving and managing payment audit log data,
 * supporting compliance requirements for payment processing.
 *
 * @author gradlemedium207
 * @version 1.0
 */
@Repository
public interface PaymentAuditLogRepository extends JpaRepository<PaymentAuditLog, Long> {

    /**
     * Finds all audit logs associated with a specific payment ID.
     * Returns logs in descending order by creation date (newest first).
     *
     * @param paymentId the ID of the payment to find audit logs for
     * @return list of PaymentAuditLog entries for the specified payment
     */
    List<PaymentAuditLog> findByPaymentId(Long paymentId);
    
    /**
     * Finds audit logs by payment ID and orders them by creation timestamp in descending order.
     * This provides a chronological view of all actions performed on a specific payment.
     *
     * @param paymentId the ID of the payment to find audit logs for
     * @return ordered list of PaymentAuditLog entries for the specified payment
     */
    @Query("SELECT pal FROM PaymentAuditLog pal WHERE pal.paymentId = :paymentId ORDER BY pal.createdAt DESC")
    List<PaymentAuditLog> findByPaymentIdOrderByCreatedAtDesc(@Param("paymentId") Long paymentId);
    
    /**
     * Finds audit logs within a specific date-time range.
     * Useful for generating compliance reports for specific time periods.
     *
     * @param startDate the start date-time of the period
     * @param endDate the end date-time of the period
     * @return list of PaymentAuditLog entries created within the specified period
     */
    @Query("SELECT pal FROM PaymentAuditLog pal WHERE pal.createdAt BETWEEN :startDate AND :endDate")
    List<PaymentAuditLog> findByDateRange(@Param("startDate") LocalDateTime startDate, 
                                          @Param("endDate") LocalDateTime endDate);
    
    /**
     * Counts the number of audit logs for a specific payment.
     * Useful for analytics and identifying payments with unusual activity.
     *
     * @param paymentId the ID of the payment
     * @return the count of audit logs for the specified payment
     */
    Long countByPaymentId(Long paymentId);
    
    // TODO: Add method to find logs by specific action types when action type enum is implemented
    
    // FIXME: Consider adding pagination support for high-volume audit log queries
    // to prevent memory issues with large result sets
}