package com.deverick.orderflow.controller;

import com.deverick.orderflow.dto.inventory.InventoryResponse;
import com.deverick.orderflow.dto.inventory.StockMovementRequest;
import com.deverick.orderflow.service.InventoryService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @GetMapping("/{productId}")
    public ResponseEntity<InventoryResponse> findByProduct(@PathVariable UUID productId) {
        return ResponseEntity.ok(inventoryService.findByProductId(productId));
    }

    @PostMapping("/{productId}/increase")
    public ResponseEntity<InventoryResponse> increase(@PathVariable UUID productId, @Valid @RequestBody StockMovementRequest request) {
        return ResponseEntity.ok(inventoryService.increase(productId, request));
    }

    @PostMapping("/{productId}/decrease")
    public ResponseEntity<InventoryResponse> decrease(@PathVariable UUID productId, @Valid @RequestBody StockMovementRequest request) {
        return ResponseEntity.ok(inventoryService.decrease(productId, request));
    }

    @PostMapping("/{productId}/reserve")
    public ResponseEntity<InventoryResponse> reserve(@PathVariable UUID productId, @Valid @RequestBody StockMovementRequest request) {
        return ResponseEntity.ok(inventoryService.reserve(productId, request));
    }

    @PostMapping("/{productId}/release")
    public ResponseEntity<InventoryResponse> release(@PathVariable UUID productId, @Valid @RequestBody StockMovementRequest request) {
        return ResponseEntity.ok(inventoryService.release(productId, request));
    }

    @PostMapping("/{productId}/confirm")
    public ResponseEntity<InventoryResponse> confirm(@PathVariable UUID productId, @Valid @RequestBody StockMovementRequest request) {
        return ResponseEntity.ok(inventoryService.confirm(productId, request));
    }
}
