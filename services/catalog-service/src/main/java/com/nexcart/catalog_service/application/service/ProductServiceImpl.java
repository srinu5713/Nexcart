package com.nexcart.catalog_service.application.service;

import com.nexcart.catalog_service.application.command.CreateProductCommand;
import com.nexcart.catalog_service.application.command.UpdateProductAttributesCommand;
import com.nexcart.catalog_service.application.command.UpdateProductCommand;
import com.nexcart.catalog_service.domain.attribute.AttributeScope;
import com.nexcart.catalog_service.domain.attribute.AttributeSet;
import com.nexcart.catalog_service.domain.attribute.AttributeValue;
import com.nexcart.catalog_service.domain.product.Product;
import com.nexcart.catalog_service.domain.repository.AttributeSetRepository;
import com.nexcart.catalog_service.domain.repository.BrandRepository;
import com.nexcart.catalog_service.domain.repository.ProductRepository;
import com.nexcart.catalog_service.domain.product.ProductStatus;
import com.nexcart.catalog_service.domain.attribute.AttributeValidationException;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final AttributeSetRepository attributeSetRepository;
    private final ProductAttributeNormalizer attributeNormalizer;
    private final BrandRepository brandRepository;

    public ProductServiceImpl(ProductRepository productRepository, AttributeSetRepository attributeSetRepository, ProductAttributeNormalizer attributeNormalizer, BrandRepository brandRepository) {
        this.productRepository = productRepository;
        this.attributeSetRepository = attributeSetRepository;
        this.attributeNormalizer = attributeNormalizer;
        this.brandRepository = brandRepository;
    }

    private void requireBrand(UUID tenantId, UUID brandId) {
        if (brandId != null && brandRepository.findById(tenantId, brandId).isEmpty()) {
            throw new IllegalArgumentException("Brand not found");
        }
    }

    @Override
    @Transactional
    public Product createProduct(CreateProductCommand command) {

        AttributeSet attributeSet = attributeSetRepository.findById(command.tenantId(), command.attributeSetId()).orElseThrow(() -> new IllegalArgumentException("Attribute set not found"));

        String slug = command.slug() == null ? null : command.slug().trim();

        if (slug == null || slug.isBlank()) {
            throw new IllegalArgumentException("Product slug is required");
        }

        if (productRepository.existsByTenantIdAndSlug(command.tenantId(), slug)) {
            throw new IllegalStateException("Product slug already exists");
        }

        List<AttributeValue> attributes = attributeNormalizer.normalize(attributeSet, AttributeScope.PRODUCT, command.attributes());

        requireBrand(command.tenantId(), command.brandId());

        Product product = Product.createDraft(command.tenantId(), command.name(), slug, command.shortDescription(), command.description(), command.brandId(), attributeSet, attributes);

        return productRepository.save(product);
    }

    @Override
    public Optional<Product> getProduct(UUID tenantId, UUID productId) {
        return productRepository.findById(tenantId, productId);
    }

    @Override
    public List<Product> getProducts(UUID tenantId) {
        return productRepository.findAllByTenantId(tenantId);
    }

    @Override
    @Transactional
    public Optional<Product> activateProduct(UUID tenantId, UUID productId) {
        return productRepository.findById(tenantId, productId).map(Product::activate).map(productRepository::save);
    }

    @Override
    @Transactional
    public Optional<Product> deactivateProduct(UUID tenantId, UUID productId) {
        return productRepository.findById(tenantId, productId).map(Product::deactivate).map(productRepository::save);
    }

    @Override
    @Transactional
    public Optional<Product> archiveProduct(UUID tenantId, UUID productId) {
        return productRepository.findById(tenantId, productId).map(Product::archive).map(productRepository::save);
    }

    @Override
    @Transactional
    public Product updateProduct(UpdateProductCommand command) {

        Product existing = productRepository.findById(command.tenantId(), command.productId()).orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND, "Product not found"));

        String newSlug = command.slug();

        if (newSlug != null) {

            newSlug = newSlug.trim();

            if (!newSlug.equals(existing.slug()) && productRepository.existsByTenantIdAndSlug(command.tenantId(), newSlug)) {

                throw new IllegalStateException("Product slug already exists");
            }
        }

        requireBrand(command.tenantId(), command.brandId());

        Product updated = existing.updateDetails(command.name(), newSlug, command.shortDescription(), command.description(), command.brandId());

        return productRepository.save(updated);
    }

    @Override
    @Transactional
    public Product updateProductAttributes(UpdateProductAttributesCommand command) {

        // 1. Retrieve the existing product
        Product product = productRepository.findById(command.tenantId(), command.productId()).orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND, "Product not found"));

        // 2. Prevent updates to archived products
        if (product.status() == ProductStatus.ARCHIVED) {
            throw new IllegalStateException("Archived products cannot be modified");
        }

        // 3. Retrieve the associated Attribute Set
        AttributeSet attributeSet = attributeSetRepository.findById(command.tenantId(), product.attributeSetId()).orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND, "Attribute set not found"));

        // 4. Build a map of existing attribute values
        Map<String, Object> mergedAttributes = new LinkedHashMap<>();

        for (AttributeValue attribute : product.attributes()) {

            mergedAttributes.put(attribute.code(), attribute.value());
        }

        // 5. Normalize the supplied PATCH values
        List<AttributeValue> normalizedUpdates = attributeNormalizer.normalize(attributeSet, AttributeScope.PRODUCT, command.attributes());

        // 6. Merge the updates
        for (AttributeValue attribute : normalizedUpdates) {

            mergedAttributes.put(attribute.code(), attribute.value());
        }

        // 7. Normalize the complete merged collection
        List<AttributeValue> normalizedAttributes = attributeNormalizer.normalize(attributeSet, AttributeScope.PRODUCT, mergedAttributes);

        // 8. Validate and create the updated domain object
        Product updatedProduct = product.updateAttributes(attributeSet, normalizedAttributes);

        // 9. Persist the updated product
        return productRepository.save(updatedProduct);
    }
}