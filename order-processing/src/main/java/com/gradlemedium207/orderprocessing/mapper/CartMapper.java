package com.gradlemedium207.orderprocessing.mapper;

import com.gradlemedium207.orderprocessing.dto.CartDto;
import com.gradlemedium207.orderprocessing.dto.CartItemDto;
import com.gradlemedium207.orderprocessing.model.CartItem;
import com.gradlemedium207.orderprocessing.model.ShoppingCart;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Mapper class for converting between Cart entities and DTOs.
 * This class provides functionality to transform ShoppingCart entities to CartDto objects
 * and vice versa, ensuring proper data transfer between layers.
 */
public class CartMapper {

    /**
     * Converts a ShoppingCart entity to a CartDto.
     *
     * @param cart the ShoppingCart entity to convert
     * @return the corresponding CartDto, or null if the input is null
     */
    public CartDto toDto(ShoppingCart cart) {
        if (cart == null) {
            return null;
        }

        CartDto cartDto = new CartDto();
        cartDto.setCartId(cart.getCartId());
        cartDto.setUserId(cart.getUserId());
        cartDto.setTotalAmount(cart.getTotalAmount());
        cartDto.setLastModified(cart.getLastModified());
        
        // Convert cart items
        List<CartItemDto> cartItemDtos = new ArrayList<>();
        if (cart.getCartItems() != null) {
            cartItemDtos = cart.getCartItems().stream()
                    .map(this::convertCartItemToDto)
                    .collect(Collectors.toList());
        }
        cartDto.setCartItems(cartItemDtos);
        
        // Set item count based on quantities
        int itemCount = 0;
        for (CartItemDto item : cartItemDtos) {
            itemCount += item.getQuantity();
        }
        cartDto.setItemCount(itemCount);

        return cartDto;
    }

    /**
     * Converts a CartDto to a ShoppingCart entity.
     *
     * @param cartDto the CartDto to convert
     * @return the corresponding ShoppingCart entity, or null if the input is null
     */
    public ShoppingCart toEntity(CartDto cartDto) {
        if (cartDto == null) {
            return null;
        }

        ShoppingCart cart = new ShoppingCart();
        cart.setCartId(cartDto.getCartId());
        cart.setUserId(cartDto.getUserId());
        cart.setTotalAmount(cartDto.getTotalAmount());
        cart.setLastModified(cartDto.getLastModified());

        // Convert cart items
        List<CartItem> cartItems = new ArrayList<>();
        if (cartDto.getCartItems() != null) {
            cartItems = cartDto.getCartItems().stream()
                    .map(itemDto -> {
                        CartItem item = convertCartItemToEntity(itemDto);
                        item.setShoppingCart(cart); // Set the bidirectional relationship
                        return item;
                    })
                    .collect(Collectors.toList());
        }
        cart.setCartItems(cartItems);

        return cart;
    }

    /**
     * Updates a ShoppingCart entity with data from a CartDto.
     * Does not update the ID field or relationships to maintain data integrity.
     *
     * @param cart the ShoppingCart entity to update
     * @param cartDto the CartDto containing updated data
     */
    public void updateEntityFromDto(ShoppingCart cart, CartDto cartDto) {
        if (cart == null || cartDto == null) {
            return;
        }

        // Only update fields that should be modifiable
        // Don't update ID fields as they are usually generated or immutable
        // We're keeping the same cart ID
        
        // Update simple fields
        cart.setUserId(cartDto.getUserId());
        cart.setTotalAmount(cartDto.getTotalAmount());
        cart.setLastModified(cartDto.getLastModified());

        // Handle cart items - this is more complex due to relationships
        // We'll remove items that are no longer in the DTO and add/update ones that are
        
        // First, create a map of existing items by product ID for easier lookup
        // FIXME: This implementation assumes CartItem has a getProductId method
        // If the relationship is different, this logic should be adjusted
        
        // Remove all items and add new ones from the DTO
        // This is a simple approach; a more efficient one would update existing items
        cart.getCartItems().clear();
        
        if (cartDto.getCartItems() != null) {
            for (CartItemDto itemDto : cartDto.getCartItems()) {
                CartItem item = convertCartItemToEntity(itemDto);
                item.setShoppingCart(cart);
                cart.getCartItems().add(item);
            }
        }
        
        // Recalculate the total
        cart.calculateTotal();
    }
    
    /**
     * Helper method to convert a CartItem entity to a CartItemDto.
     *
     * @param cartItem the CartItem entity to convert
     * @return the corresponding CartItemDto
     */
    private CartItemDto convertCartItemToDto(CartItem cartItem) {
        if (cartItem == null) {
            return null;
        }
        
        CartItemDto itemDto = new CartItemDto();
        itemDto.setCartItemId(cartItem.getCartItemId());
        itemDto.setProductId(cartItem.getProductId());
        
        // Use product data if available
        if (cartItem.getProduct() != null) {
            itemDto.setProductName(cartItem.getProduct().getName());
        }
        
        itemDto.setQuantity(cartItem.getQuantity());
        itemDto.setUnitPrice(cartItem.getUnitPrice());
        itemDto.setTotalPrice(cartItem.getTotalPrice());
        itemDto.setAddedDate(cartItem.getAddedDate());
        
        return itemDto;
    }
    
    /**
     * Helper method to convert a CartItemDto to a CartItem entity.
     *
     * @param itemDto the CartItemDto to convert
     * @return the corresponding CartItem entity
     */
    private CartItem convertCartItemToEntity(CartItemDto itemDto) {
        if (itemDto == null) {
            return null;
        }
        
        CartItem item = new CartItem();
        // Don't set ID if it's a new item being created
        if (itemDto.getCartItemId() != null) {
            item.setCartItemId(itemDto.getCartItemId());
        }
        item.setProductId(itemDto.getProductId());
        item.setQuantity(itemDto.getQuantity());
        item.setUnitPrice(itemDto.getUnitPrice());
        item.setTotalPrice(itemDto.getTotalPrice());
        item.setAddedDate(itemDto.getAddedDate());
        
        // Note: ShoppingCart reference is set by the caller
        // item.setShoppingCart(cart);
        
        return item;
    }
    
    /**
     * Converts a list of ShoppingCart entities to a list of CartDto objects.
     *
     * @param carts the list of ShoppingCart entities
     * @return the list of corresponding CartDto objects
     */
    public List<CartDto> toDtoList(List<ShoppingCart> carts) {
        if (carts == null) {
            return new ArrayList<>();
        }
        
        return carts.stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }
    
    /**
     * Converts a list of CartDto objects to a list of ShoppingCart entities.
     *
     * @param cartDtos the list of CartDto objects
     * @return the list of corresponding ShoppingCart entities
     */
    public List<ShoppingCart> toEntityList(List<CartDto> cartDtos) {
        if (cartDtos == null) {
            return new ArrayList<>();
        }
        
        return cartDtos.stream()
                .map(this::toEntity)
                .collect(Collectors.toList());
    }
}