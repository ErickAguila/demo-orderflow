package com.deverick.orderflow.mapper;

import com.deverick.orderflow.dto.order.OrderItemResponse;
import com.deverick.orderflow.dto.order.OrderResponse;
import com.deverick.orderflow.entity.Order;
import com.deverick.orderflow.entity.OrderItem;
import org.springframework.stereotype.Component;

@Component
public class OrderMapper {

    public OrderResponse toResponse(
            Order order
    ) {

        return new OrderResponse(
                order.getId(),
                order.getOrderNumber(),
                order.getCustomerId(),
                order.getStatus(),
                order.getItems()
                        .stream()
                        .map(this::toItemResponse)
                        .toList(),
                order.getSubtotal(),
                order.getTax(),
                order.getTotal(),
                order.getVersion(),
                order.getCreatedAt()
        );
    }

    private OrderItemResponse toItemResponse(
            OrderItem item
    ) {

        return new OrderItemResponse(
                item.getProduct().getId(),
                item.getProductSku(),
                item.getProductName(),
                item.getUnitPrice(),
                item.getQuantity(),
                item.getSubtotal()
        );
    }
}
