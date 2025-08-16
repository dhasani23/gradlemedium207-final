package com.gradlemedium207.paymentgateway.controller;

import com.gradlemedium207.paymentgateway.model.PaymentMethod;
import com.gradlemedium207.paymentgateway.service.PaymentMethodService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

/**
 * REST controller for payment method management endpoints including 
 * adding, updating, and removing payment methods.
 * <p>
 * This controller handles all HTTP requests related to managing a user's 
 * payment methods, such as credit cards, digital wallets, and bank transfers.
 * It provides endpoints for adding new payment methods, setting default payment methods,
 * updating existing payment methods, and removing payment methods from a user's account.
 * </p>
 */
@RestController
@RequestMapping("/api/payment-methods")
public class PaymentMethodController {

    private static final Logger log = LoggerFactory.getLogger(PaymentMethodController.class);
    
    private final PaymentMethodService paymentMethodService;
    
    /**
     * Constructor-based dependency injection for the controller.
     *
     * @param paymentMethodService Payment method management service
     */
    @Autowired
    public PaymentMethodController(PaymentMethodService paymentMethodService) {
        this.paymentMethodService = paymentMethodService;
    }
    
    /**
     * REST endpoint for adding payment methods to a user's account.
     * <p>
     * This endpoint creates a new payment method associated with the specified user.
     * </p>
     *
     * @param userId The ID of the user to add the payment method for
     * @return ResponseEntity containing the newly created payment method
     */
    @PostMapping("/users/{userId}")
    public ResponseEntity<PaymentMethod> addPaymentMethod(@PathVariable Long userId) {
        log.info("Received request to add payment method for user ID: {}", userId);
        
        try {
            PaymentMethod newPaymentMethod = paymentMethodService.addPaymentMethod(userId);
            log.info("Successfully added payment method ID: {} for user ID: {}", 
                    newPaymentMethod.getId(), userId);
            return new ResponseEntity<>(newPaymentMethod, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            log.error("Invalid request to add payment method: {}", e.getMessage());
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            log.error("Error adding payment method for user ID: {}", userId, e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * REST endpoint for retrieving all active payment methods for a specific user.
     *
     * @param userId The ID of the user
     * @return ResponseEntity containing list of the user's active payment methods
     */
    @GetMapping("/users/{userId}")
    public ResponseEntity<List<PaymentMethod>> getUserPaymentMethods(@PathVariable Long userId) {
        log.debug("Received request to get payment methods for user ID: {}", userId);
        
        try {
            List<PaymentMethod> paymentMethods = paymentMethodService.getActivePaymentMethods(userId);
            return new ResponseEntity<>(paymentMethods, HttpStatus.OK);
        } catch (Exception e) {
            log.error("Error retrieving payment methods for user ID: {}", userId, e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * REST endpoint for retrieving a specific payment method by ID.
     *
     * @param userId The ID of the user
     * @param paymentMethodId The ID of the payment method to retrieve
     * @return ResponseEntity containing the requested payment method
     */
    @GetMapping("/users/{userId}/{paymentMethodId}")
    public ResponseEntity<PaymentMethod> getPaymentMethod(@PathVariable Long userId, 
                                                         @PathVariable Long paymentMethodId) {
        log.debug("Received request to get payment method ID: {} for user ID: {}", paymentMethodId, userId);
        
        try {
            // TODO: Add method in service to get payment method by ID and userId
            // For now, we'll get all payment methods and filter
            List<PaymentMethod> paymentMethods = paymentMethodService.getActivePaymentMethods(userId);
            Optional<PaymentMethod> paymentMethod = paymentMethods.stream()
                    .filter(pm -> pm.getId().equals(paymentMethodId))
                    .findFirst();
                    
            if (paymentMethod.isPresent()) {
                return new ResponseEntity<>(paymentMethod.get(), HttpStatus.OK);
            } else {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }
        } catch (Exception e) {
            log.error("Error retrieving payment method ID: {} for user ID: {}", 
                    paymentMethodId, userId, e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * REST endpoint for retrieving the default payment method for a user.
     *
     * @param userId The ID of the user
     * @return ResponseEntity containing the user's default payment method
     */
    @GetMapping("/users/{userId}/default")
    public ResponseEntity<PaymentMethod> getDefaultPaymentMethod(@PathVariable Long userId) {
        log.debug("Received request to get default payment method for user ID: {}", userId);
        
        try {
            Optional<PaymentMethod> defaultPaymentMethod = paymentMethodService.getDefaultPaymentMethod(userId);
            
            if (defaultPaymentMethod.isPresent()) {
                return new ResponseEntity<>(defaultPaymentMethod.get(), HttpStatus.OK);
            } else {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }
        } catch (Exception e) {
            log.error("Error retrieving default payment method for user ID: {}", userId, e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * REST endpoint for setting a payment method as the default for a user.
     *
     * @param userId The ID of the user
     * @param paymentMethodId The ID of the payment method to set as default
     * @return ResponseEntity containing the updated payment method
     */
    @PutMapping("/users/{userId}/{paymentMethodId}/default")
    public ResponseEntity<PaymentMethod> setDefaultPaymentMethod(@PathVariable Long userId, 
                                                               @PathVariable Long paymentMethodId) {
        log.info("Received request to set payment method ID: {} as default for user ID: {}", 
                paymentMethodId, userId);
        
        try {
            PaymentMethod updatedPaymentMethod = 
                    paymentMethodService.setDefaultPaymentMethod(userId, paymentMethodId);
            return new ResponseEntity<>(updatedPaymentMethod, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            log.error("Invalid request to set default payment method: {}", e.getMessage());
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            log.error("Error setting payment method ID: {} as default for user ID: {}", 
                    paymentMethodId, userId, e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * REST endpoint for deactivating a payment method.
     *
     * @param userId The ID of the user
     * @param paymentMethodId The ID of the payment method to deactivate
     * @return ResponseEntity with appropriate status code
     */
    @DeleteMapping("/users/{userId}/{paymentMethodId}")
    public ResponseEntity<Void> deactivatePaymentMethod(@PathVariable Long userId, 
                                                      @PathVariable Long paymentMethodId) {
        log.info("Received request to deactivate payment method ID: {} for user ID: {}", 
                paymentMethodId, userId);
        
        try {
            paymentMethodService.deactivatePaymentMethod(userId, paymentMethodId);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } catch (IllegalArgumentException e) {
            log.error("Invalid request to deactivate payment method: {}", e.getMessage());
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            log.error("Error deactivating payment method ID: {} for user ID: {}", 
                    paymentMethodId, userId, e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * REST endpoint for validating a payment method.
     *
     * @param paymentMethodId The ID of the payment method to validate
     * @return ResponseEntity with validation result
     */
    @GetMapping("/{paymentMethodId}/validate")
    public ResponseEntity<Boolean> validatePaymentMethod(@PathVariable Long paymentMethodId) {
        log.info("Received request to validate payment method ID: {}", paymentMethodId);
        
        try {
            boolean isValid = paymentMethodService.validatePaymentMethod(paymentMethodId);
            return new ResponseEntity<>(isValid, HttpStatus.OK);
        } catch (Exception e) {
            log.error("Error validating payment method ID: {}", paymentMethodId, e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * REST endpoint for updating payment method details.
     *
     * @param userId The ID of the user
     * @param paymentMethodId The ID of the payment method to update
     * @param paymentMethod The updated payment method data
     * @return ResponseEntity containing the updated payment method
     */
    @PutMapping("/users/{userId}/{paymentMethodId}")
    public ResponseEntity<PaymentMethod> updatePaymentMethod(@PathVariable Long userId,
                                                           @PathVariable Long paymentMethodId,
                                                           @RequestBody PaymentMethod paymentMethod) {
        log.info("Received request to update payment method ID: {} for user ID: {}", 
                paymentMethodId, userId);
        
        try {
            // Ensure the payment method ID from path matches the one in the body
            if (!paymentMethodId.equals(paymentMethod.getId())) {
                log.error("Payment method ID mismatch in request");
                return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
            }
            
            // TODO: Add userId verification in service method
            PaymentMethod updatedPaymentMethod = 
                    paymentMethodService.updatePaymentMethodDetails(paymentMethodId, paymentMethod);
            return new ResponseEntity<>(updatedPaymentMethod, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            log.error("Invalid request to update payment method: {}", e.getMessage());
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            log.error("Error updating payment method ID: {} for user ID: {}", 
                    paymentMethodId, userId, e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    // TODO: Add endpoint for handling tokenized payment methods from payment providers
    
    // FIXME: Consider adding batch operations for payment methods
    
    // FIXME: Add validation for incoming payment method data
}