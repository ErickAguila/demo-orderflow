package com.deverick.orderflow.controller;

import com.deverick.orderflow.dto.order.CreateOrderRequest;
import com.deverick.orderflow.dto.order.OrderResponse;
import com.deverick.orderflow.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(
            OrderService orderService
    ) {
        this.orderService = orderService;
    }

    @PostMapping
    public ResponseEntity<OrderResponse> create(
            @Valid @RequestBody
            CreateOrderRequest request,
            UriComponentsBuilder uriBuilder
    ) {

        OrderResponse order =
                orderService.create(request);

        URI location =
                uriBuilder
                        .path(
                                "/api/v1/orders/{id}"
                        )
                        .buildAndExpand(
                                order.id()
                        )
                        .toUri();

        return ResponseEntity
                .created(location)
                .body(order);
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> findById(
            @PathVariable UUID id
    ) {

        return ResponseEntity.ok(
                orderService.findById(id)
        );
    }
}
