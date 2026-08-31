package com.deverick.orderflow.controller;

import com.deverick.orderflow.dto.inventory.InventoryResponse;
import com.deverick.orderflow.dto.inventory.StockMovementRequest;
import com.deverick.orderflow.service.InventoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Tag(name = "Inventory", description = "Gestión y control de inventario")
@RestController
@RequestMapping("/api/v1/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @Operation(summary = "Consultar inventario", description = "Obtiene el inventario asociado a un producto")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Inventario encontrado"),
            @ApiResponse(responseCode = "404", description = "No existe inventario para el producto indicado")
    })
    @GetMapping("/{productId}")
    public ResponseEntity<InventoryResponse> findByProduct(
            @Parameter(description = "Identificador del producto", example = "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa")
            @PathVariable UUID productId) {
        return ResponseEntity.ok(inventoryService.findByProductId(productId));
    }

    @Operation(summary = "Agregar stock", description = "Incrementa el stock disponible de un producto")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Stock incrementado correctamente"),
            @ApiResponse(responseCode = "400", description = "Cantidad inválida"),
            @ApiResponse(responseCode = "404", description = "No existe un producto con el identificador indicado")
    })
    @PostMapping("/{productId}/increase")
    public ResponseEntity<InventoryResponse> increase(
            @Parameter(description = "Identificador del producto", example = "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa")
            @PathVariable UUID productId,
            @Valid @RequestBody StockMovementRequest request) {
        return ResponseEntity.ok(inventoryService.increase(productId, request));
    }

    @Operation(summary = "Descontar stock", description = "Disminuye el stock disponible de un producto")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Stock descontado correctamente"),
            @ApiResponse(responseCode = "400", description = "Cantidad inválida"),
            @ApiResponse(responseCode = "404", description = "No existe inventario para el producto indicado"),
            @ApiResponse(responseCode = "409", description = "Stock insuficiente")
    })
    @PostMapping("/{productId}/decrease")
    public ResponseEntity<InventoryResponse> decrease(
            @Parameter(description = "Identificador del producto", example = "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa")
            @PathVariable UUID productId,
            @Valid @RequestBody StockMovementRequest request) {
        return ResponseEntity.ok(inventoryService.decrease(productId, request));
    }

    @Operation(summary = "Reservar stock", description = "Mueve unidades desde stock disponible a stock reservado")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Stock reservado correctamente"),
            @ApiResponse(responseCode = "400", description = "Cantidad inválida"),
            @ApiResponse(responseCode = "404", description = "No existe inventario para el producto indicado"),
            @ApiResponse(responseCode = "409", description = "Stock insuficiente")
    })
    @PostMapping("/{productId}/reserve")
    public ResponseEntity<InventoryResponse> reserve(
            @Parameter(description = "Identificador del producto", example = "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa")
            @PathVariable UUID productId,
            @Valid @RequestBody StockMovementRequest request) {
        return ResponseEntity.ok(inventoryService.reserve(productId, request));
    }

    @Operation(summary = "Liberar stock reservado", description = "Devuelve unidades reservadas al stock disponible")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Reserva liberada correctamente"),
            @ApiResponse(responseCode = "400", description = "Cantidad inválida"),
            @ApiResponse(responseCode = "404", description = "No existe inventario para el producto indicado"),
            @ApiResponse(responseCode = "409", description = "Reserva de inventario inválida")
    })
    @PostMapping("/{productId}/release")
    public ResponseEntity<InventoryResponse> release(
            @Parameter(description = "Identificador del producto", example = "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa")
            @PathVariable UUID productId,
            @Valid @RequestBody StockMovementRequest request) {
        return ResponseEntity.ok(inventoryService.release(productId, request));
    }

    @Operation(summary = "Confirmar stock reservado", description = "Descuenta definitivamente unidades previamente reservadas")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Reserva confirmada correctamente"),
            @ApiResponse(responseCode = "400", description = "Cantidad inválida"),
            @ApiResponse(responseCode = "404", description = "No existe inventario para el producto indicado"),
            @ApiResponse(responseCode = "409", description = "Reserva de inventario inválida")
    })
    @PostMapping("/{productId}/confirm")
    public ResponseEntity<InventoryResponse> confirm(
            @Parameter(description = "Identificador del producto", example = "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa")
            @PathVariable UUID productId,
            @Valid @RequestBody StockMovementRequest request) {
        return ResponseEntity.ok(inventoryService.confirm(productId, request));
    }
}
