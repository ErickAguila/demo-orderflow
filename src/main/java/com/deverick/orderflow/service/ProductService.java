package com.deverick.orderflow.service;

import com.deverick.orderflow.dto.product.CreateProductRequest;
import com.deverick.orderflow.dto.product.ProductResponse;
import com.deverick.orderflow.dto.product.UpdateProductRequest;
import com.deverick.orderflow.dto.product.UpdateProductStatusRequest;
import com.deverick.orderflow.entity.Product;
import com.deverick.orderflow.mapper.ProductMapper;
import com.deverick.orderflow.repository.ProductRepository;
import com.deverick.orderflow.shared.exception.DuplicateResourceException;
import com.deverick.orderflow.shared.exception.ResourceNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;

    public ProductService(
            ProductRepository productRepository,
            ProductMapper productMapper
    ) {
        this.productRepository = productRepository;
        this.productMapper = productMapper;
    }

    @Transactional
    public ProductResponse create(CreateProductRequest request) {
        String normalizedSku = request.sku().trim().toUpperCase();

        if (productRepository.existsBySkuIgnoreCase(normalizedSku)) {
            throw new DuplicateResourceException(
                    "Ya existe un producto con el SKU " + normalizedSku
            );
        }

        Product product = productMapper.toEntity(request);
        Product savedProduct = productRepository.save(product);

        return productMapper.toResponse(savedProduct);
    }

    @Transactional(readOnly = true)
    public ProductResponse findById(UUID id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No existe un producto con id " + id
                ));

        return productMapper.toResponse(product);
    }

    @Transactional(readOnly = true)
    public Page<ProductResponse> findAll(
            String name,
            Boolean active,
            Pageable pageable
    ) {
        Page<Product> products;
        boolean hasName =
                name != null && !name.isBlank();
        if (hasName && active != null) {
            products = productRepository
                            .findByNameContainingIgnoreCaseAndActive(
                                    name.trim(),
                                    active,
                                    pageable
                            );
        } else if (hasName) {
            products = productRepository
                            .findByNameContainingIgnoreCase(
                                    name.trim(),
                                    pageable
                            );
        } else if (active != null) {
            products = productRepository.findByActive(
                            active,
                            pageable
                    );
        } else {
            products = productRepository.findAll(pageable);
        }
        return products.map(
                productMapper::toResponse
        );
    }

    @Transactional
    public ProductResponse update(
            UUID id,
            UpdateProductRequest request
    ) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No existe un producto con id " + id
                ));

        String normalizedSku =
                request.sku().trim().toUpperCase();

        if (productRepository.existsBySkuIgnoreCaseAndIdNot(
                normalizedSku,
                id
        )) {
            throw new DuplicateResourceException(
                    "Ya existe un producto con el SKU "
                            + normalizedSku
            );
        }

        productMapper.updateEntity(
                request,
                product
        );

        Product savedProduct =
                productRepository.save(product);

        return productMapper.toResponse(savedProduct);
    }

    @Transactional
    public ProductResponse updateStatus(
            UUID id,
            UpdateProductStatusRequest request
    ) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No existe un producto con id " + id
                ));

        if (request.active()) {
            product.activate();
        } else {
            product.deactivate();
        }

        Product savedProduct = productRepository.save(product);

        return productMapper.toResponse(savedProduct);
    }
}
