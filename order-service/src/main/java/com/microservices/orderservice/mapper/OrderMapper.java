package com.microservices.orderservice.mapper;

import com.microservices.orderservice.dto.response.OrderItemResponse;
import com.microservices.orderservice.dto.response.OrderResponse;
import com.microservices.orderservice.entity.Order;
import com.microservices.orderservice.entity.OrderItem;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class OrderMapper {
    
    public OrderResponse toOrderResponse(Order order) {
        if (order == null) {
            return null;
        }
        
        return OrderResponse.builder()
                .id(order.getId())
                .userId(order.getUserId())
                .total(order.getTotal())
                .date(order.getDate())
                .status(order.getStatus())
                .statusDisplayName(order.getStatus().getDisplayName())
                .items(order.getItems().stream()
                        .map(this::toOrderItemResponse)
                        .collect(Collectors.toList()))
                .notes(order.getNotes())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .build();
    }
    
    public OrderItemResponse toOrderItemResponse(OrderItem item) {
        if (item == null) {
            return null;
        }
        
        return OrderItemResponse.builder()
                .id(item.getId())
                .productId(item.getProductId())
                .quantity(item.getQuantity())
                .price(item.getPrice())
                .subtotal(item.getSubtotal())
                .productName(item.getProductName())
                .productSize(item.getProductSize())
                .productColour(item.getProductColour())
                .build();
    }
}
