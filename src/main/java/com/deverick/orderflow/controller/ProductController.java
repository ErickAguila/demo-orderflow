package com.deverick.orderflow.controller;

import com.deverick.orderflow.dto.product.CreateProductRequest;
import com.deverick.orderflow.dto.product.ProductResponse;
import com.deverick.orderflow.dto.product.UpdateProductRequest;
import com.deverick.orderflow.dto.product.UpdateProductStatusRequest;
import com.deverick.orderflow.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @PostMapping
    public ResponseEntity<ProductResponse> create(
            @Valid @RequestBody CreateProductRequest request,
            UriComponentsBuilder uriBuilder
    ) {
        ProductResponse product = productService.create(request);

        URI location = uriBuilder
                .path("/api/v1/products/{id}")
                .buildAndExpand(product.id())
                .toUri();

        return ResponseEntity
                .created(location)
                .body(product);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> findById(
            @PathVariable UUID id
    ) {
        return ResponseEntity.ok(productService.findById(id));
    }

    @GetMapping
    public ResponseEntity<Page<ProductResponse>> findAll(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Boolean active,
            @PageableDefault(
                    size = 10,
                    sort = "name"
            ) Pageable pageable
    ) {
        return ResponseEntity.ok(
                productService.findAll(
                        name,
                        active,
                        pageable
                )
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse> update(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateProductRequest request
    ) {
        return ResponseEntity.ok(
                productService.update(id, request)
        );
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ProductResponse> updateStatus(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateProductStatusRequest request
    ) {
        return ResponseEntity.ok(
                productService.updateStatus(id, request)
        );
    }
}
