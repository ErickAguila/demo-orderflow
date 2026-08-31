package com.deverick.orderflow.controller;

import com.deverick.orderflow.dto.order.CreateOrderRequest;
import com.deverick.orderflow.dto.order.OrderResponse;
import com.deverick.orderflow.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.UUID;

@Tag(name = "Orders", description = "Gestión de pedidos")
@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @Operation(summary = "Crear pedido", description = """
            Crea un pedido y reserva automáticamente
            el inventario de sus productos.
            """)
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Pedido creado correctamente"),
            @ApiResponse(responseCode = "400", description = "Datos del pedido inválidos"),
            @ApiResponse(responseCode = "404", description = "No existe alguno de los productos solicitados"),
            @ApiResponse(responseCode = "409", description = "Stock insuficiente")
    })
    @PostMapping
    public ResponseEntity<OrderResponse> create(@Valid @RequestBody CreateOrderRequest request, UriComponentsBuilder uriBuilder) {
        OrderResponse order = orderService.create(request);
        URI location = uriBuilder.path("/api/v1/orders/{id}").buildAndExpand(order.id()).toUri();
        return ResponseEntity.created(location).body(order);
    }

    @Operation(summary = "Consultar pedido", description = "Obtiene un pedido por su identificador")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pedido encontrado"),
            @ApiResponse(responseCode = "404", description = "No existe un pedido con el identificador indicado")
    })
    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> findById(
            @Parameter(description = "Identificador del pedido", example = "bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb")
            @PathVariable UUID id) {
        return ResponseEntity.ok(orderService.findById(id));
    }

    @Operation(summary = "Cancelar pedido", description = """
            Cancela un pedido pendiente y libera
            el inventario previamente reservado.
            """)
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pedido cancelado correctamente"),
            @ApiResponse(responseCode = "404", description = "No existe un pedido con el identificador indicado"),
            @ApiResponse(responseCode = "409", description = "El pedido no se puede cancelar en su estado actual")
    })
    @PatchMapping("/{id}/cancel")
    public ResponseEntity<OrderResponse> cancel(
            @Parameter(description = "Identificador del pedido", example = "bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb")
            @PathVariable UUID id) {
        return ResponseEntity.ok(orderService.cancel(id));
    }
}
