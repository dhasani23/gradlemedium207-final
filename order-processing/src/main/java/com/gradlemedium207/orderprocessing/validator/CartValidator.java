package com.gradlemedium207.orderprocessing.validator;

import com.gradlemedium207.orderprocessing.model.CartItem;
import com.gradlemedium207.orderprocessing.model.ShoppingCart;
import com.gradlemedium207.orderprocessing.service.InventoryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * Validator class for cart business rules and constraints.
 * 
 * This class is responsible for validating shopping carts against business rules,
 * including checking cart sizes, item quantities, and product availability.
 */
@Component
public class CartValidator {
    private static final Logger logger = LoggerFactory.getLogger(CartValidator.class);
    
    // Constants for validation rules
    private static final int DEFAULT_MAX_ITEMS_PER_CART = 50;
    private static final int DEFAULT_MIN_QUANTITY_PER_ITEM = 1;
    private static final int DEFAULT_MAX_QUANTITY_PER_ITEM = 100;
    
    @Value("${order-processing.cart.max-items:50}")
    private int maxItemsPerCart = DEFAULT_MAX_ITEMS_PER_CART;
    
    @Value("${order-processing.cart.min-quantity:1}")
    private int minQuantityPerItem = DEFAULT_MIN_QUANTITY_PER_ITEM;
    
    @Value("${order-processing.cart.max-quantity:100}")
    private int maxQuantityPerItem = DEFAULT_MAX_QUANTITY_PER_ITEM;
    
    private final InventoryService inventoryService;
    
    /**
     * Constructor with required dependencies
     * 
     * @param inventoryService Service for checking product availability
     */
    @Autowired
    public CartValidator(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }
    
    /**
     * Validates shopping cart and returns validation result.
     * This is the main entry point for cart validation that performs all validation checks.
     * 
     * @param cart Shopping cart to validate
     * @return ValidationResult containing validation status and any error messages
     */
    public ValidationResult validateCart(ShoppingCart cart) {
        logger.debug("Validating shopping cart with ID: {}", cart != null ? cart.getCartId() : "null");
        
        ValidationResult result = new ValidationResult();
        
        if (cart == null) {
            result.addError("Shopping cart cannot be null");
            return result;
        }
        
        if (cart.getUserId() == null) {
            result.addError("Shopping cart must be associated with a user");
        }
        
        if (cart.getCartItems() == null) {
            result.addError("Shopping cart items list cannot be null");
            return result;
        }
        
        // Validate cart size
        if (!validateCartSize(cart)) {
            result.addError("Cart exceeds maximum allowed items: " + maxItemsPerCart);
        }
        
        // Validate cart items
        ValidationResult itemsResult = validateCartItems(cart.getCartItems());
        result.merge(itemsResult);
        
        // Validate item availability
        ValidationResult availabilityResult = validateItemAvailability(cart.getCartItems());
        result.merge(availabilityResult);
        
        // Check for inconsistencies in total amount calculation
        BigDecimal calculatedTotal = cart.calculateTotal();
        if (cart.getTotalAmount() != null && calculatedTotal.compareTo(cart.getTotalAmount()) != 0) {
            result.addError("Cart total amount is inconsistent with item prices and quantities");
        }
        
        logger.debug("Shopping cart validation completed. Valid: {}, Errors count: {}", 
                result.isValid(), result.getErrors().size());
        
        return result;
    }
    
    /**
     * Validates cart items for quantity and basic constraints.
     * 
     * @param cartItems List of cart items to validate
     * @return ValidationResult containing validation status and any error messages
     */
    public ValidationResult validateCartItems(List<CartItem> cartItems) {
        logger.debug("Validating {} cart items", cartItems != null ? cartItems.size() : 0);
        ValidationResult result = new ValidationResult();
        
        if (cartItems == null) {
            result.addError("Cart items list cannot be null");
            return result;
        }
        
        if (cartItems.isEmpty()) {
            // Empty cart is valid, but you might want to add a warning
            logger.debug("Cart is empty");
        }
        
        for (int i = 0; i < cartItems.size(); i++) {
            CartItem item = cartItems.get(i);
            
            if (item == null) {
                result.addError("Cart contains null item at position " + i);
                continue;
            }
            
            if (item.getProductId() == null) {
                result.addError("Cart item at position " + i + " has null product ID");
            }
            
            if (item.getUnitPrice() == null || item.getUnitPrice().compareTo(BigDecimal.ZERO) < 0) {
                result.addError("Cart item for product " + item.getProductId() + " has invalid unit price");
            }
            
            if (!validateItemQuantity(item.getQuantity())) {
                result.addError("Cart item for product " + item.getProductId() + 
                        " has invalid quantity " + item.getQuantity() + 
                        ". Quantity must be between " + minQuantityPerItem + 
                        " and " + maxQuantityPerItem);
            }
            
            // Check if total price is consistent with unit price * quantity
            BigDecimal expectedTotal = item.calculateTotalPrice();
            if (item.getTotalPrice() != null && expectedTotal.compareTo(item.getTotalPrice()) != 0) {
                result.addError("Cart item for product " + item.getProductId() + 
                        " has inconsistent total price");
            }
        }
        
        return result;
    }
    
    /**
     * Validates item quantity constraints.
     * 
     * @param quantity Item quantity to validate
     * @return true if quantity is valid, false otherwise
     */
    public boolean validateItemQuantity(Integer quantity) {
        if (quantity == null) {
            return false;
        }
        
        return quantity >= minQuantityPerItem && quantity <= maxQuantityPerItem;
    }
    
    /**
     * Validates cart size constraints.
     * 
     * @param cart Shopping cart to validate
     * @return true if cart size is valid, false otherwise
     */
    public boolean validateCartSize(ShoppingCart cart) {
        if (cart == null || cart.getCartItems() == null) {
            return false;
        }
        
        return cart.getCartItems().size() <= maxItemsPerCart;
    }
    
    /**
     * Validates availability of items in cart by checking inventory.
     * 
     * @param cartItems List of cart items to validate
     * @return ValidationResult containing validation status and any error messages
     */
    public ValidationResult validateItemAvailability(List<CartItem> cartItems) {
        logger.debug("Validating availability for {} cart items", cartItems != null ? cartItems.size() : 0);
        ValidationResult result = new ValidationResult();
        
        if (cartItems == null) {
            result.addError("Cart items list cannot be null");
            return result;
        }
        
        for (CartItem item : cartItems) {
            if (item == null || item.getProductId() == null || item.getQuantity() == null) {
                continue; // Skip invalid items, they're caught by other validations
            }
            
            try {
                if (!inventoryService.checkInventoryAvailability(item.getProductId(), item.getQuantity())) {
                    result.addError("Insufficient inventory for product ID " + item.getProductId() + 
                            ", requested: " + item.getQuantity());
                }
            } catch (Exception e) {
                logger.error("Error validating inventory for product ID: " + item.getProductId(), e);
                result.addError("Error checking availability for product ID " + item.getProductId() + 
                        ": " + e.getMessage());
                
                // FIXME: Consider how to handle transient errors vs. permanent failures
                // If inventory service is temporarily unavailable, we might want to
                // distinguish this from actual inventory shortages
            }
        }
        
        return result;
    }
    
    /**
     * Sets the maximum allowed number of items per cart
     * 
     * @param maxItemsPerCart Maximum item count per cart
     */
    public void setMaxItemsPerCart(int maxItemsPerCart) {
        if (maxItemsPerCart < 1) {
            throw new IllegalArgumentException("Maximum items per cart must be positive");
        }
        this.maxItemsPerCart = maxItemsPerCart;
    }
    
    /**
     * Sets the minimum allowed quantity per item
     * 
     * @param minQuantityPerItem Minimum quantity per item
     */
    public void setMinQuantityPerItem(int minQuantityPerItem) {
        if (minQuantityPerItem < 1) {
            throw new IllegalArgumentException("Minimum quantity per item must be positive");
        }
        this.minQuantityPerItem = minQuantityPerItem;
    }
    
    /**
     * Sets the maximum allowed quantity per item
     * 
     * @param maxQuantityPerItem Maximum quantity per item
     */
    public void setMaxQuantityPerItem(int maxQuantityPerItem) {
        if (maxQuantityPerItem < 1) {
            throw new IllegalArgumentException("Maximum quantity per item must be positive");
        }
        if (maxQuantityPerItem < minQuantityPerItem) {
            throw new IllegalArgumentException("Maximum quantity cannot be less than minimum quantity");
        }
        this.maxQuantityPerItem = maxQuantityPerItem;
    }
}