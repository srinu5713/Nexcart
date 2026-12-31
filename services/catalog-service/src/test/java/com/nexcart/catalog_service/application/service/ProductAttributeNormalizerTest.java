package com.nexcart.catalog_service.application.service;

import com.nexcart.catalog_service.domain.attribute.*;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ProductAttributeNormalizerTest {

    private final ProductAttributeNormalizer normalizer =
            new ProductAttributeNormalizer();

    private final UUID tenantId = UUID.randomUUID();

    @Test
    void shouldNormalizeInteger() {

        AttributeSet set = createSet(
                "storage",
                AttributeDataType.INTEGER
        );

        List<AttributeValue> result = normalizer.normalize(
                set,
                AttributeScope.PRODUCT,
                Map.of("storage", 256L)
        );

        assertEquals(256, result.getFirst().value());
    }

    @Test
    void shouldNormalizeDecimal() {

        AttributeSet set = createSet(
                "display_size",
                AttributeDataType.DECIMAL
        );

        List<AttributeValue> result = normalizer.normalize(
                set,
                AttributeScope.PRODUCT,
                Map.of("display_size", 6.2)
        );

        assertEquals(
                new BigDecimal("6.2"),
                result.getFirst().value()
        );
    }

    @Test
    void shouldRejectUnknownAttribute() {

        AttributeSet set = createSet(
                "storage",
                AttributeDataType.INTEGER
        );

        assertThrows(
                AttributeValidationException.class,
                () -> normalizer.normalize(
                        set,
                        AttributeScope.PRODUCT,
                        Map.of("unknown", 100)
                )
        );
    }

    @Test
    void shouldRejectInvalidInteger() {

        AttributeSet set = createSet(
                "storage",
                AttributeDataType.INTEGER
        );

        assertThrows(
                AttributeValidationException.class,
                () -> normalizer.normalize(
                        set,
                        AttributeScope.PRODUCT,
                        Map.of("storage", "256GB")
                )
        );
    }

    @Test
    void shouldAcceptAlreadyNormalizedDate() {

        AttributeSet set = createSet(
                "launch",
                AttributeDataType.DATE
        );

        LocalDate date = LocalDate.of(2026, 1, 2);

        List<AttributeValue> result = normalizer.normalize(
                set,
                AttributeScope.PRODUCT,
                Map.of("launch", date)
        );

        assertEquals(date, result.getFirst().value());
    }

    @Test
    void shouldRejectIntegerOutOfRange() {

        AttributeSet set = createSet(
                "storage",
                AttributeDataType.INTEGER
        );

        assertThrows(
                AttributeValidationException.class,
                () -> normalizer.normalize(
                        set,
                        AttributeScope.PRODUCT,
                        Map.of("storage", 99_999_999_999L)
                )
        );
    }

    private AttributeSet createSet(
            String code,
            AttributeDataType type
    ) {

        AttributeDefinition definition =
                new AttributeDefinition(
                        UUID.randomUUID(),
                        tenantId,
                        code,
                        code,
                        type,
                        AttributeScope.PRODUCT,
                        true,
                        true,
                        true,
                        false,
                        null,
                        List.of()
                );

        return new AttributeSet(
                UUID.randomUUID(),
                tenantId,
                "test_set",
                "Test Set",
                List.of(definition)
        );
    }
}