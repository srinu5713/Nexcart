package com.nexcart.catalog_service.api.controller;

import com.nexcart.catalog_service.api.mapper.ProductApiMapper;

import com.nexcart.catalog_service.application.command.CreateProductCommand;
import com.nexcart.catalog_service.application.service.ProductService;

import com.nexcart.catalog_service.domain.product.Product;

import com.nexcart.catalog_service.generated.api.ProductsApi;

import com.nexcart.catalog_service.generated.model.CreateProductRequest;
import com.nexcart.catalog_service.generated.model.ProductResponse;
import com.nexcart.catalog_service.generated.model.UpdateProductAttributesRequest;
import com.nexcart.catalog_service.generated.model.UpdateProductRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
public class ProductController implements ProductsApi {

    private final ProductService productService;

    private final ProductApiMapper productApiMapper;

    public ProductController(
            ProductService productService,
            ProductApiMapper productApiMapper
    ) {

        this.productService = productService;
        this.productApiMapper = productApiMapper;
    }

    @Override
    public ResponseEntity<List<ProductResponse>> listProducts(
            UUID xTenantId
    ) {

        List<ProductResponse> products =
                productService.getProducts(xTenantId)
                        .stream()
                        .map(productApiMapper::toResponse)
                        .toList();

        return ResponseEntity.ok(products);
    }

    @Override
    public ResponseEntity<ProductResponse> updateProduct(
            UUID xTenantId,
            UUID productId,
            UpdateProductRequest updateProductRequest
    ) {

        var command = productApiMapper.toUpdateCommand(
                xTenantId,
                productId,
                updateProductRequest
        );

        Product updatedProduct =
                productService.updateProduct(command);

        return ResponseEntity.ok(
                productApiMapper.toResponse(updatedProduct)
        );
    }

    @Override
    public ResponseEntity<ProductResponse> updateProductAttributes(
            UUID xTenantId,
            UUID productId,
            UpdateProductAttributesRequest request
    ) {

        var command =
                productApiMapper.toUpdateAttributesCommand(
                        xTenantId,
                        productId,
                        request
                );

        Product updatedProduct =
                productService.updateProductAttributes(command);

        return ResponseEntity.ok(
                productApiMapper.toResponse(updatedProduct)
        );
    }


    @Override
    public ResponseEntity<ProductResponse> getProductById(
            UUID xTenantId,
            UUID productId
    ) {

        return toResponse(
                productService.getProduct(
                        xTenantId,
                        productId
                )
        );
    }

    @Override
    public ResponseEntity<ProductResponse> createProduct(
            UUID xTenantId,
            CreateProductRequest createProductRequest
    ) {

        CreateProductCommand command =
                productApiMapper.toCommand(
                        xTenantId,
                        createProductRequest
                );

        Product createdProduct =
                productService.createProduct(command);

        URI location = URI.create(
                ProductsApi.PATH_LIST_PRODUCTS
                        + "/"
                        + createdProduct.id()
        );

        return ResponseEntity
                .created(location)
                .body(
                        productApiMapper.toResponse(
                                createdProduct
                        )
                );
    }

    @Override
    public ResponseEntity<ProductResponse> activateProduct(
            UUID xTenantId,
            UUID productId
    ) {

        return toResponse(
                productService.activateProduct(
                        xTenantId,
                        productId
                )
        );
    }

    @Override
    public ResponseEntity<ProductResponse> deactivateProduct(
            UUID xTenantId,
            UUID productId
    ) {

        return toResponse(
                productService.deactivateProduct(
                        xTenantId,
                        productId
                )
        );
    }

    @Override
    public ResponseEntity<ProductResponse> archiveProduct(
            UUID xTenantId,
            UUID productId
    ) {

        return toResponse(
                productService.archiveProduct(
                        xTenantId,
                        productId
                )
        );
    }

    private ResponseEntity<ProductResponse> toResponse(
            Optional<Product> product
    ) {

        return product
                .map(productApiMapper::toResponse)
                .map(ResponseEntity::ok)
                .orElseGet(
                        () -> ResponseEntity.notFound().build()
                );
    }
}