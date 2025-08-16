package com.gradlemedium207.orderprocessing.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.gradlemedium207.orderprocessing.dto.AddToCartRequest;
import com.gradlemedium207.orderprocessing.dto.CartDto;
import com.gradlemedium207.orderprocessing.service.CartService;

/**
 * REST controller for shopping cart operations.
 * 
 * This controller provides endpoints for managing shopping cart operations:
 * - Add items to cart
 * - Remove items from cart
 * - Update item quantities
 * - Get cart contents
 * - Clear cart
 */
@RestController
@RequestMapping("/api/carts")
public class CartController {

    private final CartService cartService;

    /**
     * Constructor with dependency injection.
     *
     * @param cartService the service for cart operations
     */
    @Autowired
    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    /**
     * Adds an item to the shopping cart.
     *
     * @param request the request containing user ID, product ID and quantity
     * @return the updated cart DTO with HTTP status
     */
    @PostMapping
    public ResponseEntity<CartDto> addToCart(@RequestBody AddToCartRequest request) {
        // Validate request
        if (request == null || request.getUserId() == null || request.getProductId() == null || request.getQuantity() <= 0) {
            return ResponseEntity.badRequest().build();
        }
        
        try {
            CartDto updatedCart = cartService.addItemToCart(
                    request.getUserId(), 
                    request.getProductId(), 
                    request.getQuantity());
            return ResponseEntity.ok(updatedCart);
        } catch (Exception e) {
            // FIXME: Add more specific exception handling based on defined exceptions
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Removes an item from the shopping cart.
     *
     * @param userId the ID of the user whose cart is being modified
     * @param productId the ID of the product to remove
     * @return the updated cart DTO with HTTP status
     */
    @DeleteMapping("/{userId}/items/{productId}")
    public ResponseEntity<CartDto> removeFromCart(@PathVariable Long userId, @PathVariable Long productId) {
        if (userId == null || productId == null) {
            return ResponseEntity.badRequest().build();
        }
        
        try {
            CartDto updatedCart = cartService.removeItemFromCart(userId, productId);
            return ResponseEntity.ok(updatedCart);
        } catch (Exception e) {
            // TODO: Implement proper exception handling with custom exceptions
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Updates the quantity of an item in the cart.
     *
     * @param userId the ID of the user whose cart is being modified
     * @param productId the ID of the product to update
     * @param quantity the new quantity
     * @return the updated cart DTO with HTTP status
     */
    @PutMapping("/{userId}/items/{productId}")
    public ResponseEntity<CartDto> updateCartItem(
            @PathVariable Long userId, 
            @PathVariable Long productId, 
            @RequestParam Integer quantity) {
        
        if (userId == null || productId == null || quantity == null || quantity < 0) {
            return ResponseEntity.badRequest().build();
        }
        
        try {
            // If quantity is 0, remove the item from cart
            if (quantity == 0) {
                return removeFromCart(userId, productId);
            }
            
            CartDto updatedCart = cartService.updateCartItemQuantity(userId, productId, quantity);
            return ResponseEntity.ok(updatedCart);
        } catch (Exception e) {
            // TODO: Implement proper exception handling for different scenarios
            // like product not found, cart not found, etc.
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Retrieves the shopping cart for a user.
     *
     * @param userId the ID of the user whose cart is being retrieved
     * @return the cart DTO with HTTP status
     */
    @GetMapping("/{userId}")
    public ResponseEntity<CartDto> getCart(@PathVariable Long userId) {
        if (userId == null) {
            return ResponseEntity.badRequest().build();
        }
        
        try {
            CartDto cart = cartService.getCartByUserId(userId);
            
            // If cart is empty but exists, return empty cart
            if (cart != null) {
                return ResponseEntity.ok(cart);
            } else {
                // FIXME: Consider if a 404 is appropriate or if an empty cart should be returned
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Clears all items from the shopping cart.
     *
     * @param userId the ID of the user whose cart is being cleared
     * @return HTTP status with no content
     */
    @DeleteMapping("/{userId}")
    public ResponseEntity<Void> clearCart(@PathVariable Long userId) {
        if (userId == null) {
            return ResponseEntity.badRequest().build();
        }
        
        try {
            cartService.clearCart(userId);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            // TODO: Add specific exception handling for cart not found
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}