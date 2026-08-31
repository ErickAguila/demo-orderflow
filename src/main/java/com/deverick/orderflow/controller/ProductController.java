package com.deverick.orderflow.controller;

import com.deverick.orderflow.dto.product.CreateProductRequest;
import com.deverick.orderflow.dto.product.ProductResponse;
import com.deverick.orderflow.dto.product.UpdateProductRequest;
import com.deverick.orderflow.dto.product.UpdateProductStatusRequest;
import com.deverick.orderflow.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.UUID;

@Tag(name = "Products", description = "Administración del catálogo de productos")
@RestController
@RequestMapping("/api/v1/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @Operation(summary = "Crear producto", description = "Crea un nuevo producto en el catálogo")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Producto creado correctamente"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Datos del producto inválidos"
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Ya existe un producto con el mismo SKU"
            )
    })
    @PostMapping
    public ResponseEntity<ProductResponse> create(@Valid @RequestBody CreateProductRequest request, UriComponentsBuilder uriBuilder) {
        ProductResponse product = productService.create(request);

        URI location = uriBuilder.path("/api/v1/products/{id}").buildAndExpand(product.id()).toUri();

        return ResponseEntity.created(location).body(product);
    }

    @Operation(summary = "Consultar producto", description = "Obtiene un producto por su identificador")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Producto encontrado"),
            @ApiResponse(responseCode = "404", description = "No existe un producto con el identificador indicado")
    })
    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> findById(
            @Parameter(description = "Identificador del producto", example = "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa")
            @PathVariable UUID id) {
        return ResponseEntity.ok(productService.findById(id));
    }

    @Operation(summary = "Listar productos", description = """
            Permite consultar productos utilizando
            paginación, ordenamiento y filtros.
            """)
    @ApiResponse(responseCode = "200", description = "Productos obtenidos correctamente")
    @GetMapping
    public ResponseEntity<Page<ProductResponse>> findAll(@Parameter(description = "Filtro por nombre del producto", example = "Notebook")
                                                         @RequestParam(required = false) String name,
                                                         @Parameter(description = "Filtro por estado activo del producto", example = "true")
                                                         @RequestParam(required = false) Boolean active,
                                                         @ParameterObject
                                                         @PageableDefault(size = 10, sort = "name") Pageable pageable) {
        return ResponseEntity.ok(productService.findAll(name, active, pageable));
    }

    @Operation(summary = "Actualizar producto", description = "Actualiza los datos editables de un producto")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Producto actualizado correctamente"),
            @ApiResponse(responseCode = "400", description = "Datos del producto inválidos"),
            @ApiResponse(responseCode = "404", description = "No existe un producto con el identificador indicado"),
            @ApiResponse(responseCode = "409", description = "Ya existe un producto con el mismo SKU")
    })
    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse> update(
            @Parameter(description = "Identificador del producto", example = "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa")
            @PathVariable UUID id,
            @Valid @RequestBody UpdateProductRequest request) {
        return ResponseEntity.ok(productService.update(id, request));
    }

    @Operation(summary = "Actualizar estado de producto", description = "Activa o desactiva un producto del catálogo")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Estado del producto actualizado correctamente"),
            @ApiResponse(responseCode = "400", description = "Datos del estado inválidos"),
            @ApiResponse(responseCode = "404", description = "No existe un producto con el identificador indicado")
    })
    @PatchMapping("/{id}/status")
    public ResponseEntity<ProductResponse> updateStatus(
            @Parameter(description = "Identificador del producto", example = "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa")
            @PathVariable UUID id,
            @Valid @RequestBody UpdateProductStatusRequest request) {
        return ResponseEntity.ok(productService.updateStatus(id, request));
    }

    @GetMapping("saludar")
    public ResponseEntity<String> hellow(){
        return ResponseEntity.ok("Hola Erick, esto ahora funciona");
    }
}
