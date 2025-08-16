package com.gradlemedium207.orderprocessing.mapper;

import com.gradlemedium207.orderprocessing.dto.OrderDto;
import com.gradlemedium207.orderprocessing.dto.OrderItemDto;
import com.gradlemedium207.orderprocessing.model.Order;
import com.gradlemedium207.orderprocessing.model.OrderItem;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Mapper class for converting between Order entities and DTOs.
 * This class provides methods to map between the domain model and data transfer objects,
 * ensuring proper separation of concerns between the domain layer and presentation layer.
 * It handles both single entity/DTO conversions and collections of entities/DTOs.
 *
 * @author gradlemedium207
 * @version 1.0
 */
public class OrderMapper {

    /**
     * Converts an Order entity to an OrderDto.
     *
     * @param order the Order entity to convert
     * @return the corresponding OrderDto or null if input is null
     */
    public OrderDto toDto(Order order) {
        if (order == null) {
            return null;
        }

        OrderDto orderDto = new OrderDto();
        orderDto.setOrderId(order.getOrderId());
        orderDto.setUserId(order.getUserId());
        orderDto.setOrderStatus(order.getOrderStatus());
        orderDto.setOrderType(order.getOrderType());
        orderDto.setTotalAmount(order.getTotalAmount());
        orderDto.setOrderDate(order.getOrderDate());
        orderDto.setShippingAddress(order.getShippingAddress());
        orderDto.setPaymentStatus(order.getPaymentStatus());
        orderDto.setShippingStatus(order.getShippingStatus());

        // Convert order items
        if (order.getOrderItems() != null && !order.getOrderItems().isEmpty()) {
            List<OrderItemDto> orderItemDtos = order.getOrderItems().stream()
                    .map(this::convertOrderItemToDto)
                    .collect(Collectors.toList());
            orderDto.setOrderItems(orderItemDtos);
        } else {
            orderDto.setOrderItems(new ArrayList<>());
        }

        // Set customer info if user is available
        if (order.getUser() != null) {
            // TODO: Add proper user name and email mapping when User class is available
            orderDto.setCustomerName(order.getUser().getFirstName() + " " + order.getUser().getLastName());
            orderDto.setCustomerEmail(order.getUser().getEmail());
        }

        return orderDto;
    }

    /**
     * Converts an OrderDto to an Order entity.
     *
     * @param orderDto the OrderDto to convert
     * @return the corresponding Order entity or null if input is null
     */
    public Order toEntity(OrderDto orderDto) {
        if (orderDto == null) {
            return null;
        }

        Order order = new Order();
        updateEntityFromDto(order, orderDto);
        return order;
    }

    /**
     * Converts a list of Order entities to a list of OrderDtos.
     *
     * @param orders the list of Order entities to convert
     * @return a list of corresponding OrderDtos or empty list if input is null
     */
    public List<OrderDto> toDtoList(List<Order> orders) {
        if (orders == null) {
            return Collections.emptyList();
        }

        return orders.stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    /**
     * Updates an Order entity from an OrderDto.
     * This method is useful for update operations where you want to modify
     * an existing entity with values from a DTO without creating a new entity.
     *
     * @param order the Order entity to update
     * @param orderDto the OrderDto containing the new values
     */
    public void updateEntityFromDto(Order order, OrderDto orderDto) {
        if (order == null || orderDto == null) {
            return;
        }

        // Update basic fields
        order.setOrderId(orderDto.getOrderId());
        order.setUserId(orderDto.getUserId());
        order.setOrderStatus(orderDto.getOrderStatus());
        order.setOrderType(orderDto.getOrderType());
        order.setTotalAmount(orderDto.getTotalAmount());
        order.setOrderDate(orderDto.getOrderDate());
        order.setShippingAddress(orderDto.getShippingAddress());
        order.setPaymentStatus(orderDto.getPaymentStatus());
        order.setShippingStatus(orderDto.getShippingStatus());

        // Update order items - this is more complex as we need to handle item associations
        // FIXME: This is a simplistic implementation that replaces all items
        // A more sophisticated approach would be to update existing items, add new ones,
        // and remove deleted ones, keeping object references intact.
        if (orderDto.getOrderItems() != null) {
            List<OrderItem> orderItems = orderDto.getOrderItems().stream()
                    .map(itemDto -> {
                        OrderItem item = new OrderItem();
                        item.setOrderItemId(itemDto.getOrderItemId());
                        item.setProductId(itemDto.getProductId());
                        item.setQuantity(itemDto.getQuantity());
                        item.setUnitPrice(itemDto.getUnitPrice());
                        item.setTotalPrice(itemDto.getTotalPrice());
                        item.setOrder(order); // Set the bidirectional relationship
                        return item;
                    })
                    .collect(Collectors.toList());
            
            order.setOrderItems(orderItems);
        } else {
            order.setOrderItems(new ArrayList<>());
        }

        // Recalculate totals to ensure consistency
        order.calculateTotalAmount();
    }

    /**
     * Helper method to convert an OrderItem entity to an OrderItemDto.
     *
     * @param orderItem the OrderItem to convert
     * @return the corresponding OrderItemDto
     */
    private OrderItemDto convertOrderItemToDto(OrderItem orderItem) {
        if (orderItem == null) {
            return null;
        }

        OrderItemDto dto = new OrderItemDto();
        dto.setOrderItemId(orderItem.getOrderItemId());
        dto.setProductId(orderItem.getProductId());
        dto.setQuantity(orderItem.getQuantity());
        dto.setUnitPrice(orderItem.getUnitPrice());
        dto.setTotalPrice(orderItem.getTotalPrice());

        // Set product name if product is available
        if (orderItem.getProduct() != null) {
            dto.setProductName(orderItem.getProduct().getName());
        } else {
            // TODO: Consider retrieving product name from product service when not loaded
            dto.setProductName("Unknown Product");
        }

        return dto;
    }

    /**
     * Helper method to convert an OrderItemDto to an OrderItem entity.
     * 
     * @param itemDto the OrderItemDto to convert
     * @param order the parent Order for the item
     * @return the corresponding OrderItem
     */
    private OrderItem convertDtoToOrderItem(OrderItemDto itemDto, Order order) {
        if (itemDto == null) {
            return null;
        }

        OrderItem item = new OrderItem();
        item.setOrderItemId(itemDto.getOrderItemId());
        item.setProductId(itemDto.getProductId());
        item.setQuantity(itemDto.getQuantity());
        item.setUnitPrice(itemDto.getUnitPrice());
        item.setTotalPrice(itemDto.getTotalPrice());
        item.setOrder(order);
        
        return item;
    }
}