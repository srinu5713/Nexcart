package com.nexcart.catalog_service.domain.product;

import com.nexcart.catalog_service.domain.attribute.*;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ProductVariantTest {

    private final UUID tenantId = UUID.randomUUID();

    @Test
    void shouldCreateVariantWithAttributes() {

        AttributeSet set = createAttributeSet();
        Product product = createProduct(set);

        ProductVariant variant = ProductVariant.createDraft(
                product,
                set,
                "S24-BLK-256",
                "Black 256GB",
                null,
                List.of(
                        new AttributeValue("color", "BLACK"),
                        new AttributeValue("storage", 256)
                )
        );

        assertEquals(product.id(), variant.productId());
        assertEquals(tenantId, variant.tenantId());
        assertEquals(2, variant.attributes().size());
        assertEquals(VariantStatus.DRAFT, variant.status());
    }

    @Test
    void shouldRejectMissingRequiredVariantAttribute() {

        AttributeSet set = createAttributeSet();
        Product product = createProduct(set);

        assertThrows(
                AttributeValidationException.class,
                () -> ProductVariant.createDraft(
                        product,
                        set,
                        "S24-BLK",
                        "Black",
                        null,
                        List.of(
                                new AttributeValue("color", "BLACK")
                        )
                )
        );
    }

    @Test
    void shouldRejectInvalidEnumValue() {

        AttributeSet set = createAttributeSet();
        Product product = createProduct(set);

        assertThrows(
                AttributeValidationException.class,
                () -> ProductVariant.createDraft(
                        product,
                        set,
                        "S24-PURPLE-256",
                        "Purple 256GB",
                        null,
                        List.of(
                                new AttributeValue("color", "PURPLE"),
                                new AttributeValue("storage", 256)
                        )
                )
        );
    }

    @Test
    void shouldUpdateVariantAttributes() {

        AttributeSet set = createAttributeSet();
        Product product = createProduct(set);

        ProductVariant original = createVariant(product, set);

        ProductVariant updated = original.updateAttributes(
                product,
                set,
                List.of(
                        new AttributeValue("color", "WHITE"),
                        new AttributeValue("storage", 512)
                )
        );

        assertEquals(
                "WHITE",
                updated.attributes().getFirst().value()
        );

        assertEquals(
                "BLACK",
                original.attributes().getFirst().value()
        );
    }

    @Test
    void shouldRejectModificationOfArchivedVariant() {

        AttributeSet set = createAttributeSet();
        Product product = createProduct(set);

        ProductVariant archived =
                createVariant(product, set).archive();

        assertThrows(
                IllegalStateException.class,
                () -> archived.updateAttributes(
                        product,
                        set,
                        List.of(
                                new AttributeValue("color", "WHITE"),
                                new AttributeValue("storage", 512)
                        )
                )
        );
    }

    @Test
    void shouldPreserveVariantLifecycle() {

        AttributeSet set = createAttributeSet();
        Product product = createProduct(set);

        ProductVariant draft = createVariant(product, set);
        ProductVariant active = draft.activate();
        ProductVariant inactive = active.deactivate();
        ProductVariant archived = inactive.archive();

        assertEquals(VariantStatus.DRAFT, draft.status());
        assertEquals(VariantStatus.ACTIVE, active.status());
        assertEquals(VariantStatus.INACTIVE, inactive.status());
        assertEquals(VariantStatus.ARCHIVED, archived.status());

        assertThrows(
                IllegalStateException.class,
                archived::activate
        );
    }

    private ProductVariant createVariant(
            Product product,
            AttributeSet set
    ) {

        return ProductVariant.createDraft(
                product,
                set,
                "S24-BLK-256",
                "Black 256GB",
                null,
                List.of(
                        new AttributeValue("color", "BLACK"),
                        new AttributeValue("storage", 256)
                )
        );
    }

    private Product createProduct(AttributeSet set) {

        return Product.createDraft(
                tenantId,
                "Samsung Galaxy S24",
                "samsung-galaxy-s24",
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

        AttributeDefinition storage = new AttributeDefinition(
                UUID.randomUUID(),
                tenantId,
                "storage",
                "Storage",
                AttributeDataType.INTEGER,
                AttributeScope.VARIANT,
                true,
                true,
                true,
                true,
                "GB",
                List.of()
        );

        return new AttributeSet(
                UUID.randomUUID(),
                tenantId,
                "smartphone",
                "Smartphone",
                List.of(color, storage)
        );
    }
}