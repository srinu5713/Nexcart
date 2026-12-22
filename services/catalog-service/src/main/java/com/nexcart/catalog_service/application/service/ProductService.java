package com.nexcart.catalog_service.application.service;

import com.nexcart.catalog_service.application.command.CreateProductCommand;
import com.nexcart.catalog_service.application.command.UpdateProductCommand;
import com.nexcart.catalog_service.application.command.UpdateProductAttributesCommand;
import com.nexcart.catalog_service.domain.product.Product;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProductService {

    Product createProduct(CreateProductCommand command);

    Optional<Product> getProduct(
            UUID tenantId,
            UUID productId
    );

    List<Product> getProducts(
            UUID tenantId
    );

    Optional<Product> activateProduct(
            UUID tenantId,
            UUID productId
    );

    Optional<Product> deactivateProduct(
            UUID tenantId,
            UUID productId
    );

    Optional<Product> archiveProduct(
            UUID tenantId,
            UUID productId
    );

    Product updateProduct(UpdateProductCommand command);

    Product updateProductAttributes(UpdateProductAttributesCommand command);
}