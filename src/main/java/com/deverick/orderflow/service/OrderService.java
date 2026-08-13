package com.deverick.orderflow.service;

import com.deverick.orderflow.dto.order.CreateOrderItemRequest;
import com.deverick.orderflow.dto.order.CreateOrderRequest;
import com.deverick.orderflow.dto.order.OrderResponse;
import com.deverick.orderflow.entity.Order;
import com.deverick.orderflow.entity.OrderItem;
import com.deverick.orderflow.entity.Product;
import com.deverick.orderflow.mapper.OrderMapper;
import com.deverick.orderflow.repository.OrderRepository;
import com.deverick.orderflow.repository.ProductRepository;
import com.deverick.orderflow.shared.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final InventoryService inventoryService;
    private final OrderMapper orderMapper;

    public OrderService(OrderRepository orderRepository, ProductRepository productRepository, InventoryService inventoryService, OrderMapper orderMapper) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.inventoryService = inventoryService;
        this.orderMapper = orderMapper;
    }

    @Transactional
    public OrderResponse create(CreateOrderRequest request) {

        String orderNumber = generateOrderNumber();

        Order order = new Order(request.customerId(), orderNumber);

        for (CreateOrderItemRequest itemRequest : request.items()) {

            Product product = productRepository.findById(itemRequest.productId()).orElseThrow(() -> new ResourceNotFoundException("No existe un producto con id " + itemRequest.productId()));

            if (!product.isActive()) {
                throw new IllegalStateException("El producto " + product.getSku() + " no está disponible");
            }

            /*
             * Reserva stock.
             */
            inventoryService.reserveStock(itemRequest.productId(), itemRequest.quantity());

            /*
             * Creamos snapshot del producto.
             */
            OrderItem orderItem = new OrderItem(product, itemRequest.quantity());

            order.addItem(orderItem);
        }

        Order savedOrder = orderRepository.save(order);

        return orderMapper.toResponse(savedOrder);
    }

    @Transactional(readOnly = true)
    public OrderResponse findById(UUID id) {

        Order order = orderRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("No existe un pedido con id " + id));

        return orderMapper.toResponse(order);
    }

    @Transactional
    public OrderResponse cancel(UUID orderId) {

        Order order = orderRepository.findById(orderId).orElseThrow(() -> new ResourceNotFoundException("No existe un pedido con id " + orderId));

        order.cancel();

        for (OrderItem item : order.getItems()) {

            inventoryService.releaseStock(item.getProduct().getId(), item.getQuantity());
        }

        Order savedOrder = orderRepository.save(order);

        return orderMapper.toResponse(savedOrder);
    }

    private String generateOrderNumber() {

        return "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
