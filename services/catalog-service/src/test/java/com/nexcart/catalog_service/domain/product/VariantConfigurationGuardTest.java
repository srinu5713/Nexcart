package com.nexcart.catalog_service.domain.product;

import com.nexcart.catalog_service.domain.attribute.*;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class VariantConfigurationGuardTest {

    private final UUID tenantId = UUID.randomUUID();

    @Test
    void shouldRejectDuplicateVariantConfiguration() {

        AttributeSet set = createAttributeSet();
        Product product = createProduct(set);

        ProductVariant existing = variant(
                product,
                set,
                "SKU-001",
                "BLACK"
        );

        ProductVariant candidate = variant(
                product,
                set,
                "SKU-002",
                "BLACK"
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> VariantConfigurationGuard.ensureUnique(
                        set,
                        candidate,
                        List.of(existing)
                )
        );
    }

    @Test
    void shouldAllowDifferentVariantConfiguration() {

        AttributeSet set = createAttributeSet();
        Product product = createProduct(set);

        ProductVariant existing = variant(
                product,
                set,
                "SKU-001",
                "BLACK"
        );

        ProductVariant candidate = variant(
                product,
                set,
                "SKU-002",
                "WHITE"
        );

        assertDoesNotThrow(
                () -> VariantConfigurationGuard.ensureUnique(
                        set,
                        candidate,
                        List.of(existing)
                )
        );
    }

    @Test
    void shouldIgnoreVariantsOfOtherProducts() {

        AttributeSet set = createAttributeSet();

        Product firstProduct = createProduct(set);
        Product secondProduct = createProduct(set);

        ProductVariant existing = variant(
                firstProduct,
                set,
                "SKU-001",
                "BLACK"
        );

        ProductVariant candidate = variant(
                secondProduct,
                set,
                "SKU-002",
                "BLACK"
        );

        assertDoesNotThrow(
                () -> VariantConfigurationGuard.ensureUnique(
                        set,
                        candidate,
                        List.of(existing)
                )
        );
    }

    /** Stored attributes are read back from JSON, where 1.50 becomes the Double 1.5. */
    @Test
    void shouldDetectDuplicateDecimalReadBackFromJson() {

        AttributeDefinition width = new AttributeDefinition(
                UUID.randomUUID(),
                tenantId,
                "width",
                "Width",
                AttributeDataType.DECIMAL,
                AttributeScope.VARIANT,
                true,
                true,
                true,
                true,
                null,
                List.of()
        );

        AttributeSet set = new AttributeSet(
                UUID.randomUUID(),
                tenantId,
                "shoes",
                "Shoes",
                List.of(width)
        );

        Product product = createProduct(set);

        ProductVariant candidate = ProductVariant.createDraft(
                product,
                set,
                "SKU-002",
                "Second",
                null,
                List.of(new AttributeValue("width", new BigDecimal("1.50")))
        );

        ProductVariant stored = new ProductVariant(
                UUID.randomUUID(),
                tenantId,
                product.id(),
                "SKU-001",
                "First",
                null,
                List.of(new AttributeValue("width", 1.5)),
                VariantStatus.DRAFT,
                candidate.createdAt(),
                candidate.updatedAt(),
                0L
        );

        assertThrows(
                DuplicateVariantConfigurationException.class,
                () -> VariantConfigurationGuard.ensureUnique(
                        set,
                        candidate,
                        List.of(stored)
                )
        );
    }

    private ProductVariant variant(
            Product product,
            AttributeSet set,
            String sku,
            String color
    ) {

        return ProductVariant.createDraft(
                product,
                set,
                sku,
                color,
                null,
                List.of(new AttributeValue("color", color))
        );
    }

    private Product createProduct(AttributeSet set) {

        return Product.createDraft(
                tenantId,
                "Test Product",
                "test-product",
                null,
                null,
                null,
                set,
                List.of()
        );
    }

    private AttributeSet createAttributeSet() {

        AttributeDefinition color = new AttributeDefinition(
                UUID.randomUUID(),
                tenantId,
                "color",
                "Color",
                AttributeDataType.ENUM,
                AttributeScope.VARIANT,
                true,
                true,
                true,
                true,
                null,
                List.of("BLACK", "WHITE")
        );

        return new AttributeSet(
                UUID.randomUUID(),
                tenantId,
                "clothing",
                "Clothing",
                List.of(color)
        );
    }
}