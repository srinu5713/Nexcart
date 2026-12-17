package com.nexcart.catalog_service.domain.product;

import com.nexcart.catalog_service.domain.attribute.*;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ProductTest {

    private final UUID tenantId = UUID.randomUUID();

    @Test
    void shouldCreateProductWithValidAttributes() {

        AttributeSet set = createAttributeSet();

        Product product = Product.createDraft(
                tenantId,
                "Samsung Galaxy S24",
                "samsung-galaxy-s24",
                "Smartphone",
                "Flagship Android smartphone",
                null,
                set,
                List.of(
                        new AttributeValue("display_size", 6)
                )
        );

        assertEquals(ProductStatus.DRAFT, product.status());
        assertEquals(set.id(), product.attributeSetId());
        assertEquals(1, product.attributes().size());
    }

    @Test
    void shouldRejectInvalidAttributeType() {

        AttributeSet set = createAttributeSet();

        assertThrows(
                AttributeValidationException.class,
                () -> Product.createDraft(
                        tenantId,
                        "Samsung Galaxy S24",
                        "samsung-galaxy-s24",
                        null,
                        null,
                        null,
                        set,
                        List.of(
                                new AttributeValue(
                                        "display_size",
                                        "six"
                                )
                        )
                )
        );
    }

    @Test
    void shouldRejectCrossTenantAttributeSet() {

        AttributeSet foreignSet = new AttributeSet(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "smartphone",
                "Smartphone",
                List.of()
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> Product.createDraft(
                        tenantId,
                        "Test Product",
                        "test-product",
                        null,
                        null,
                        null,
                        foreignSet,
                        List.of()
                )
        );
    }

    @Test
    void shouldUpdateProductAttributes() {

        AttributeSet set = createAttributeSet();

        Product original = createProduct(set);

        Product updated = original.updateAttributes(
                set,
                List.of(
                        new AttributeValue("display_size", 7)
                )
        );

        assertEquals(
                7,
                updated.attributes().getFirst().value()
        );

        assertEquals(
                6,
                original.attributes().getFirst().value()
        );
    }

    @Test
    void shouldRejectModificationOfArchivedProduct() {

        AttributeSet set = createAttributeSet();

        Product archived = createProduct(set).archive();

        assertThrows(
                IllegalStateException.class,
                () -> archived.updateAttributes(
                        set,
                        List.of(
                                new AttributeValue("display_size", 7)
                        )
                )
        );
    }

    @Test
    void shouldPreserveProductLifecycle() {

        Product draft = createProduct(createAttributeSet());

        Product active = draft.activate();
        Product inactive = active.deactivate();
        Product archived = inactive.archive();

        assertEquals(ProductStatus.DRAFT, draft.status());
        assertEquals(ProductStatus.ACTIVE, active.status());
        assertEquals(ProductStatus.INACTIVE, inactive.status());
        assertEquals(ProductStatus.ARCHIVED, archived.status());

        assertThrows(
                IllegalStateException.class,
                archived::activate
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
                List.of(
                        new AttributeValue("display_size", 6)
                )
        );
    }

    private AttributeSet createAttributeSet() {

        AttributeDefinition display = new AttributeDefinition(
                UUID.randomUUID(),
                tenantId,
                "display_size",
                "Display Size",
                AttributeDataType.INTEGER,
                AttributeScope.PRODUCT,
                true,
                true,
                true,
                false,
                "inch",
                List.of()
        );

        return new AttributeSet(
                UUID.randomUUID(),
                tenantId,
                "smartphone",
                "Smartphone",
                List.of(display)
        );
    }
}