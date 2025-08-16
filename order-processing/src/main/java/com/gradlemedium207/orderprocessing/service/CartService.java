package com.gradlemedium207.orderprocessing.service;

import com.gradlemedium207.orderprocessing.model.ShoppingCart;
import com.gradlemedium207.orderprocessing.model.CartItem;
import com.gradlemedium207.orderprocessing.repository.ShoppingCartRepository;
import com.gradlemedium207.orderprocessing.repository.CartItemRepository;
import com.gradlemedium207.productcatalog.service.ProductService;
import com.gradlemedium207.orderprocessing.dto.CreateOrderRequest;
import com.gradlemedium207.orderprocessing.dto.OrderItemDto;
import com.gradlemedium207.orderprocessing.dto.CartDto;
import com.gradlemedium207.orderprocessing.dto.CartItemDto;
import com.gradlemedium207.orderprocessing.exception.CartNotFoundException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Service class for managing shopping cart operations.
 * Provides functionality for manipulating items in cart and converting carts to orders.
 * 
 * @author gradlemedium207
 */
@Service
public class CartService {
    
    private final ShoppingCartRepository shoppingCartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductService productService;

    /**
     * Constructor for dependency injection.
     *
     * @param shoppingCartRepository Repository for shopping cart data access
     * @param cartItemRepository Repository for cart item data access
     * @param productService Service for product operations
     */
    @Autowired
    public CartService(ShoppingCartRepository shoppingCartRepository, 
                      CartItemRepository cartItemRepository,
                      ProductService productService) {
        this.shoppingCartRepository = shoppingCartRepository;
        this.cartItemRepository = cartItemRepository;
        this.productService = productService;
    }

    /**
     * Adds an item to the user's cart. If the item already exists, quantity will be increased.
     * If the user doesn't have a cart, a new one will be created.
     *
     * @param userId ID of the user
     * @param productId ID of the product to add
     * @param quantity Quantity to add
     * @return Updated shopping cart as CartDto
     */
    @Transactional
    public CartDto addItemToCart(Long userId, Long productId, Integer quantity) {
        ShoppingCart cart = addToCart(userId, productId, quantity);
        return convertToDto(cart);
    }
    
    /**
     * Adds an item to the user's cart. If the item already exists, quantity will be increased.
     * If the user doesn't have a cart, a new one will be created.
     *
     * @param userId ID of the user
     * @param productId ID of the product to add
     * @param quantity Quantity to add
     * @return Updated shopping cart
     */
    @Transactional
    public ShoppingCart addToCart(Long userId, Long productId, Integer quantity) {
        // Validate inputs
        if (userId == null || productId == null || quantity == null || quantity <= 0) {
            throw new IllegalArgumentException("Invalid inputs for adding item to cart");
        }
        
        // Check if product exists and is available
        if (!isProductValid(productId)) {
            throw new IllegalArgumentException("Product not found or not available");
        }
        
        // Get or create shopping cart for the user
        ShoppingCart cart = getOrCreateCart(userId);
        
        // Check if the product is already in the cart
        CartItem existingItem = cartItemRepository.findByCartIdAndProductId(cart.getCartId(), productId);
        
        if (existingItem != null) {
            // Update existing item quantity
            existingItem.updateQuantity(existingItem.getQuantity() + quantity);
            existingItem = cartItemRepository.save(existingItem);
        } else {
            // Create new cart item
            CartItem newItem = createCartItem(cart.getCartId(), productId, quantity);
            cart.addItem(newItem);
        }
        
        // Recalculate cart totals and update timestamp
        cart.calculateTotal();
        cart.setLastModified(LocalDateTime.now());
        
        return shoppingCartRepository.save(cart);
    }

    /**
     * Removes an item from the user's cart.
     *
     * @param userId ID of the user
     * @param productId ID of the product to remove
     * @return Updated shopping cart as CartDto
     * @throws CartNotFoundException if the user doesn't have a cart
     */
    @Transactional
    public CartDto removeItemFromCart(Long userId, Long productId) {
        ShoppingCart cart = removeFromCart(userId, productId);
        return convertToDto(cart);
    }

    /**
     * Removes an item from the user's cart.
     *
     * @param userId ID of the user
     * @param productId ID of the product to remove
     * @return Updated shopping cart
     * @throws CartNotFoundException if the user doesn't have a cart
     */
    @Transactional
    public ShoppingCart removeFromCart(Long userId, Long productId) {
        // Check if cart exists for user
        ShoppingCart cart = findCartByUserId(userId);
        
        // Find the item in the cart
        CartItem itemToRemove = cartItemRepository.findByCartIdAndProductId(cart.getCartId(), productId);
        
        if (itemToRemove == null) {
            // Item not found in cart - nothing to remove
            return cart;
        }
        
        // Remove the item
        cart.removeItem(itemToRemove);
        cartItemRepository.deleteByCartIdAndProductId(cart.getCartId(), productId);
        
        // Update cart totals and timestamp
        cart.calculateTotal();
        cart.setLastModified(LocalDateTime.now());
        
        return shoppingCartRepository.save(cart);
    }

    /**
     * Updates the quantity of an item in the cart.
     * If quantity is zero or negative, the item will be removed from cart.
     *
     * @param userId ID of the user
     * @param productId ID of the product to update
     * @param quantity New quantity (must be positive)
     * @return Updated shopping cart as CartDto
     * @throws CartNotFoundException if the user doesn't have a cart
     */
    @Transactional
    public CartDto updateCartItemQuantity(Long userId, Long productId, Integer quantity) {
        ShoppingCart cart = updateItemQuantity(userId, productId, quantity);
        return convertToDto(cart);
    }
    
    /**
     * Updates the quantity of an item in the cart.
     * If quantity is zero or negative, the item will be removed from cart.
     *
     * @param userId ID of the user
     * @param productId ID of the product to update
     * @param quantity New quantity (must be positive)
     * @return Updated shopping cart
     * @throws CartNotFoundException if the user doesn't have a cart
     */
    @Transactional
    public ShoppingCart updateItemQuantity(Long userId, Long productId, Integer quantity) {
        // Handle remove case
        if (quantity <= 0) {
            return removeFromCart(userId, productId);
        }
        
        // Find the cart
        ShoppingCart cart = findCartByUserId(userId);
        
        // Find the item in the cart
        CartItem itemToUpdate = cartItemRepository.findByCartIdAndProductId(cart.getCartId(), productId);
        
        if (itemToUpdate == null) {
            // Item not found, create it
            return addToCart(userId, productId, quantity);
        }
        
        // Update item quantity
        itemToUpdate.updateQuantity(quantity);
        cartItemRepository.save(itemToUpdate);
        
        // Update cart totals and timestamp
        cart.calculateTotal();
        cart.setLastModified(LocalDateTime.now());
        
        return shoppingCartRepository.save(cart);
    }

    /**
     * Retrieves the shopping cart for a user.
     *
     * @param userId ID of the user
     * @return User's shopping cart as CartDto
     * @throws CartNotFoundException if the user doesn't have a cart
     */
    @Transactional(readOnly = true)
    public CartDto getCartByUserId(Long userId) {
        ShoppingCart cart = findCartByUserId(userId);
        return convertToDto(cart);
    }

    /**
     * Clears all items from the user's cart.
     *
     * @param userId ID of the user
     * @throws CartNotFoundException if the user doesn't have a cart
     */
    @Transactional
    public void clearCart(Long userId) {
        // Find the cart
        ShoppingCart cart = findCartByUserId(userId);
        
        // Delete all items
        cartItemRepository.deleteByCartId(cart.getCartId());
        
        // Update cart
        cart.clearCart();
        cart.setLastModified(LocalDateTime.now());
        
        shoppingCartRepository.save(cart);
    }

    /**
     * Converts the user's cart to an order request.
     * Note: This method does not clear the cart or create the actual order.
     *
     * @param userId ID of the user
     * @return CreateOrderRequest object with cart items
     * @throws CartNotFoundException if the user doesn't have a cart
     */
    @Transactional(readOnly = true)
    public CreateOrderRequest convertCartToOrder(Long userId) {
        // Find the cart with items
        ShoppingCart cart = findCartByUserId(userId);
        
        // Check if cart has items
        if (cart.getCartItems() == null || cart.getCartItems().isEmpty()) {
            throw new IllegalStateException("Cannot create an order from an empty cart");
        }
        
        // Convert cart items to order items
        List<OrderItemDto> orderItems = new ArrayList<>();
        
        for (CartItem cartItem : cart.getCartItems()) {
            OrderItemDto orderItemDto = new OrderItemDto();
            orderItemDto.setProductId(cartItem.getProductId());
            orderItemDto.setQuantity(cartItem.getQuantity());
            orderItemDto.setUnitPrice(cartItem.getUnitPrice());
            
            // Get product details if needed
            // TODO: Enhance with more product details like name from ProductService
            
            orderItems.add(orderItemDto);
        }
        
        // Create order request
        CreateOrderRequest orderRequest = new CreateOrderRequest();
        orderRequest.setUserId(userId);
        orderRequest.setOrderItems(orderItems);
        
        // Additional order details can be set here
        // FIXME: Address and payment details should be obtained from user profile or input
        
        return orderRequest;
    }
    
    /**
     * Converts a ShoppingCart entity to a CartDto.
     *
     * @param cart ShoppingCart entity
     * @return CartDto representation
     */
    private CartDto convertToDto(ShoppingCart cart) {
        if (cart == null) {
            return null;
        }
        
        CartDto dto = new CartDto();
        dto.setId(cart.getCartId());
        dto.setUserId(cart.getUserId());
        dto.setCreatedAt(cart.getLastModified());  // Use lastModified as the created date as well
        dto.setUpdatedAt(cart.getLastModified());
        dto.setSubtotal(cart.getTotalAmount());
        
        // Convert cart items to DTOs
        if (cart.getCartItems() != null) {
            for (CartItem item : cart.getCartItems()) {
                CartItemDto itemDto = new CartItemDto();
                itemDto.setId(item.getCartItemId());
                itemDto.setCartId(item.getCartId());
                itemDto.setProductId(item.getProductId());
                itemDto.setQuantity(item.getQuantity());
                itemDto.setUnitPrice(item.getUnitPrice());
                itemDto.setTotalPrice(item.getTotalPrice());
                
                // Get product name from product service if available
                try {
                    itemDto.setProductName(productService.getProductById(item.getProductId()).getName());
                } catch (Exception e) {
                    // If product name can't be retrieved, use placeholder
                    itemDto.setProductName("Product #" + item.getProductId());
                }
                
                dto.getCartItems().add(itemDto);
            }
        }
        
        return dto;
    }
    
    // ---------------------- Helper Methods ----------------------
    
    /**
     * Finds cart by user ID or throws an exception.
     *
     * @param userId ID of the user
     * @return ShoppingCart for the user
     * @throws CartNotFoundException if cart not found
     */
    private ShoppingCart findCartByUserId(Long userId) {
        ShoppingCart cart = shoppingCartRepository.findByUserId(userId);
        if (cart == null) {
            throw new CartNotFoundException("Shopping cart not found for user ID: " + userId);
        }
        return cart;
    }
    
    /**
     * Gets existing cart or creates a new one for the user.
     *
     * @param userId ID of the user
     * @return ShoppingCart (existing or new)
     */
    private ShoppingCart getOrCreateCart(Long userId) {
        ShoppingCart cart = shoppingCartRepository.findByUserId(userId);
        
        if (cart == null) {
            // Create new cart for user
            cart = new ShoppingCart();
            cart.setUserId(userId);
            cart.setTotalAmount(BigDecimal.ZERO);
            cart.setLastModified(LocalDateTime.now());
            cart = shoppingCartRepository.save(cart);
        }
        
        return cart;
    }
    
    /**
     * Creates a new cart item entity.
     *
     * @param cartId ID of the cart
     * @param productId ID of the product
     * @param quantity Quantity of the product
     * @return Saved CartItem entity
     */
    private CartItem createCartItem(Long cartId, Long productId, Integer quantity) {
        // Get product details from product service
        BigDecimal unitPrice = getProductPrice(productId);
        
        CartItem item = new CartItem();
        item.setCartId(cartId);
        item.setProductId(productId);
        item.setQuantity(quantity);
        item.setUnitPrice(unitPrice);
        item.setAddedDate(LocalDateTime.now());
        item.calculateTotalPrice();
        
        return cartItemRepository.save(item);
    }
    
    /**
     * Checks if a product exists and is available.
     *
     * @param productId ID of the product
     * @return true if product is valid
     */
    private boolean isProductValid(Long productId) {
        try {
            // Use ProductService to check if the product exists and is available
            // FIXME: Implement proper stock availability check
            return productService.getProductById(productId) != null;
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * Gets the price of a product.
     *
     * @param productId ID of the product
     * @return Price of the product
     */
    private BigDecimal getProductPrice(Long productId) {
        try {
            // Use ProductService to get product price
            return productService.getProductById(productId).getPrice();
        } catch (Exception e) {
            // Log the error
            // FIXME: Handle this error more gracefully
            throw new IllegalStateException("Could not retrieve product price for ID: " + productId);
        }
    }
}