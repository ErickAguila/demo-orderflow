package com.deverick.orderflow.service;

import com.deverick.orderflow.dto.inventory.InventoryResponse;
import com.deverick.orderflow.dto.inventory.StockMovementRequest;
import com.deverick.orderflow.entity.Inventory;
import com.deverick.orderflow.entity.Product;
import com.deverick.orderflow.mapper.InventoryMapper;
import com.deverick.orderflow.repository.InventoryRepository;
import com.deverick.orderflow.repository.ProductRepository;
import com.deverick.orderflow.shared.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final ProductRepository productRepository;
    private final InventoryMapper inventoryMapper;

    public InventoryService(InventoryRepository inventoryRepository, ProductRepository productRepository, InventoryMapper inventoryMapper) {
        this.inventoryRepository = inventoryRepository;
        this.productRepository = productRepository;
        this.inventoryMapper = inventoryMapper;
    }

    @Transactional(readOnly = true)
    public InventoryResponse findByProductId(UUID productId) {
        Inventory inventory = findInventory(productId);

        return inventoryMapper.toResponse(inventory);
    }

    @Transactional
    public InventoryResponse increase(UUID productId, StockMovementRequest request) {
        Inventory inventory = getOrCreateInventory(productId);

        inventory.increase(request.quantity());

        Inventory saved = inventoryRepository.save(inventory);

        return inventoryMapper.toResponse(saved);
    }

    @Transactional
    public InventoryResponse decrease(UUID productId, StockMovementRequest request) {
        Inventory inventory = findInventory(productId);

        inventory.decrease(request.quantity());

        Inventory saved = inventoryRepository.save(inventory);

        return inventoryMapper.toResponse(saved);
    }

    @Transactional
    public InventoryResponse reserve(UUID productId, StockMovementRequest request) {

        Inventory inventory = findInventory(productId);

        inventory.reserve(request.quantity());

        Inventory saved = inventoryRepository.save(inventory);

        return inventoryMapper.toResponse(saved);
    }

    @Transactional
    public InventoryResponse release(UUID productId, StockMovementRequest request) {

        Inventory inventory = findInventory(productId);

        inventory.release(request.quantity());

        Inventory saved = inventoryRepository.save(inventory);

        return inventoryMapper.toResponse(saved);
    }

    @Transactional
    public InventoryResponse confirm(UUID productId, StockMovementRequest request) {

        Inventory inventory = findInventory(productId);

        inventory.confirm(request.quantity());

        Inventory saved = inventoryRepository.save(inventory);

        return inventoryMapper.toResponse(saved);
    }

    @Transactional
    public void reserveStock(UUID productId, int quantity) {

        Inventory inventory = findInventory(productId);

        inventory.reserve(quantity);

        inventoryRepository.save(inventory);
    }

    @Transactional
    public void releaseStock(UUID productId, int quantity) {

        Inventory inventory = findInventory(productId);

        inventory.release(quantity);

        inventoryRepository.save(inventory);
    }

    @Transactional
    public void confirmStock(UUID productId, int quantity) {

        Inventory inventory = findInventory(productId);

        inventory.confirm(quantity);

        inventoryRepository.save(inventory);
    }

    private Inventory findInventory(UUID productId) {
        return inventoryRepository.findByProductId(productId).orElseThrow(() -> new ResourceNotFoundException("No existe inventario para el producto " + productId));
    }

    private Inventory getOrCreateInventory(UUID productId) {
        return inventoryRepository.findByProductId(productId).orElseGet(() -> {
            Product product = productRepository.findById(productId).orElseThrow(() -> new ResourceNotFoundException("No existe un producto con id " + productId));

            return new Inventory(product);
        });
    }
}
