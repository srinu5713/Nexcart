package com.nexcart.catalog_service.application.service;

import com.nexcart.catalog_service.application.command.CreateProductCommand;

import com.nexcart.catalog_service.domain.attribute.AttributeScope;
import com.nexcart.catalog_service.domain.attribute.AttributeSet;
import com.nexcart.catalog_service.domain.attribute.AttributeValue;

import com.nexcart.catalog_service.domain.product.Product;

import com.nexcart.catalog_service.domain.repository.AttributeSetRepository;
import com.nexcart.catalog_service.domain.repository.ProductRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class ProductApplicationService {

    private final ProductRepository productRepository;
    private final AttributeSetRepository attributeSetRepository;
    private final ProductAttributeNormalizer attributeNormalizer;

    public ProductApplicationService(
            ProductRepository productRepository,
            AttributeSetRepository attributeSetRepository,
            ProductAttributeNormalizer attributeNormalizer
    ) {

        this.productRepository = productRepository;
        this.attributeSetRepository = attributeSetRepository;
        this.attributeNormalizer = attributeNormalizer;
    }

    @Transactional
    public Product createProduct(CreateProductCommand command) {

        AttributeSet attributeSet = attributeSetRepository
                .findById(
                        command.tenantId(),
                        command.attributeSetId()
                )
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Attribute set not found"
                        )
                );

        String slug = command.slug() == null
                ? null
                : command.slug().trim();

        if (slug == null || slug.isBlank()) {
            throw new IllegalArgumentException(
                    "Product slug is required"
            );
        }

        if (productRepository.existsByTenantIdAndSlug(
                command.tenantId(),
                slug
        )) {

            throw new IllegalStateException(
                    "Product slug already exists"
            );
        }

        List<AttributeValue> attributes =
                attributeNormalizer.normalize(
                        attributeSet,
                        AttributeScope.PRODUCT,
                        command.attributes()
                );

        Product product = Product.createDraft(
                command.tenantId(),
                command.name(),
                slug,
                command.shortDescription(),
                command.description(),
                command.brandId(),
                attributeSet,
                attributes
        );

        return productRepository.save(product);
    }

    public Optional<Product> getProduct(
            UUID tenantId,
            UUID productId
    ) {

        return productRepository.findById(
                tenantId,
                productId
        );
    }

    public List<Product> getProducts(UUID tenantId) {

        return productRepository.findAllByTenantId(
                tenantId
        );
    }

    @Transactional
    public Optional<Product> activateProduct(
            UUID tenantId,
            UUID productId
    ) {

        return productRepository
                .findById(tenantId, productId)
                .map(Product::activate)
                .map(productRepository::save);
    }

    @Transactional
    public Optional<Product> deactivateProduct(
            UUID tenantId,
            UUID productId
    ) {

        return productRepository
                .findById(tenantId, productId)
                .map(Product::deactivate)
                .map(productRepository::save);
    }

    @Transactional
    public Optional<Product> archiveProduct(
            UUID tenantId,
            UUID productId
    ) {

        return productRepository
                .findById(tenantId, productId)
                .map(Product::archive)
                .map(productRepository::save);
    }
}
