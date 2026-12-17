package com.nexcart.catalog_service.api.controller;

import com.nexcart.catalog_service.api.dto.CreateProductRequest;
import com.nexcart.catalog_service.api.dto.ProductResponse;

import com.nexcart.catalog_service.application.command.CreateProductCommand;
import com.nexcart.catalog_service.application.service.ProductApplicationService;

import com.nexcart.catalog_service.domain.product.Product;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/catalog/products")
public class ProductController {

    private final ProductApplicationService productService;

    public ProductController(
            ProductApplicationService productService
    ) {
        this.productService = productService;
    }

    @GetMapping
    public ResponseEntity<List<ProductResponse>> listProducts(
            @RequestHeader("X-Tenant-Id") UUID tenantId
    ) {

        List<ProductResponse> products =
                productService.getProducts(tenantId)
                        .stream()
                        .map(ProductResponse::from)
                        .toList();

        return ResponseEntity.ok(products);
    }

    @GetMapping("/{productId}")
    public ResponseEntity<ProductResponse> getProductById(
            @RequestHeader("X-Tenant-Id") UUID tenantId,
            @PathVariable UUID productId
    ) {

        return toResponse(
                productService.getProduct(
                        tenantId,
                        productId
                )
        );
    }

    @PostMapping
    public ResponseEntity<ProductResponse> createProduct(
            @RequestHeader("X-Tenant-Id") UUID tenantId,
            @Valid @RequestBody CreateProductRequest request
    ) {

        CreateProductCommand command =
                new CreateProductCommand(
                        tenantId,
                        request.attributeSetId(),
                        request.name(),
                        request.slug(),
                        request.shortDescription(),
                        request.description(),
                        request.brandId(),
                        request.attributes()
                );

        Product createdProduct =
                productService.createProduct(command);

        URI location = URI.create(
                "/api/v1/catalog/products/"
                        + createdProduct.id()
        );

        return ResponseEntity
                .created(location)
                .body(ProductResponse.from(createdProduct));
    }

    @PostMapping("/{productId}/activate")
    public ResponseEntity<ProductResponse> activateProduct(
            @RequestHeader("X-Tenant-Id") UUID tenantId,
            @PathVariable UUID productId
    ) {

        return toResponse(
                productService.activateProduct(
                        tenantId,
                        productId
                )
        );
    }

    @PostMapping("/{productId}/deactivate")
    public ResponseEntity<ProductResponse> deactivateProduct(
            @RequestHeader("X-Tenant-Id") UUID tenantId,
            @PathVariable UUID productId
    ) {

        return toResponse(
                productService.deactivateProduct(
                        tenantId,
                        productId
                )
        );
    }

    @PostMapping("/{productId}/archive")
    public ResponseEntity<ProductResponse> archiveProduct(
            @RequestHeader("X-Tenant-Id") UUID tenantId,
            @PathVariable UUID productId
    ) {

        return toResponse(
                productService.archiveProduct(
                        tenantId,
                        productId
                )
        );
    }

    private ResponseEntity<ProductResponse> toResponse(
            Optional<Product> product
    ) {

        return product
                .map(ProductResponse::from)
                .map(ResponseEntity::ok)
                .orElseGet(() ->
                        ResponseEntity.notFound().build()
                );
    }
}