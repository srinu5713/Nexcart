package com.nexcart.catalog_service.domain.attribute;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class AttributeValidatorTest {

    private final UUID tenantId = UUID.randomUUID();

    @Test
    void shouldAcceptValidIntegerAttribute() {

        AttributeDefinition ram = definition(
                "ram",
                AttributeDataType.INTEGER,
                AttributeScope.VARIANT,
                true,
                List.of()
        );

        AttributeSet set = attributeSet(ram);

        assertDoesNotThrow(() ->
                AttributeValidator.validate(
                        set,
                        AttributeScope.VARIANT,
                        List.of(
                                new AttributeValue("ram", 8)
                        )
                )
        );
    }

    @Test
    void shouldRejectInvalidIntegerValue() {

        AttributeDefinition ram = definition(
                "ram",
                AttributeDataType.INTEGER,
                AttributeScope.VARIANT,
                true,
                List.of()
        );

        AttributeSet set = attributeSet(ram);

        assertThrows(
                AttributeValidationException.class,
                () -> AttributeValidator.validate(
                        set,
                        AttributeScope.VARIANT,
                        List.of(
                                new AttributeValue(
                                        "ram",
                                        "8GB"
                                )
                        )
                )
        );
    }

    @Test
    void shouldRejectMissingRequiredAttribute() {

        AttributeDefinition ram = definition(
                "ram",
                AttributeDataType.INTEGER,
                AttributeScope.VARIANT,
                true,
                List.of()
        );

        AttributeSet set = attributeSet(ram);

        assertThrows(
                AttributeValidationException.class,
                () -> AttributeValidator.validate(
                        set,
                        AttributeScope.VARIANT,
                        List.of()
                )
        );
    }

    @Test
    void shouldAcceptAllowedEnumValue() {

        AttributeDefinition color = definition(
                "color",
                AttributeDataType.ENUM,
                AttributeScope.VARIANT,
                true,
                List.of("BLACK", "WHITE", "BLUE")
        );

        AttributeSet set = attributeSet(color);

        assertDoesNotThrow(() ->
                AttributeValidator.validate(
                        set,
                        AttributeScope.VARIANT,
                        List.of(
                                new AttributeValue(
                                        "color",
                                        "BLACK"
                                )
                        )
                )
        );
    }

    @Test
    void shouldRejectUnknownEnumValue() {

        AttributeDefinition color = definition(
                "color",
                AttributeDataType.ENUM,
                AttributeScope.VARIANT,
                true,
                List.of("BLACK", "WHITE", "BLUE")
        );

        AttributeSet set = attributeSet(color);

        assertThrows(
                AttributeValidationException.class,
                () -> AttributeValidator.validate(
                        set,
                        AttributeScope.VARIANT,
                        List.of(
                                new AttributeValue(
                                        "color",
                                        "PURPLE"
                                )
                        )
                )
        );
    }

    @Test
    void shouldRejectUnknownAttribute() {

        AttributeSet set = attributeSet(
                definition(
                        "ram",
                        AttributeDataType.INTEGER,
                        AttributeScope.VARIANT,
                        false,
                        List.of()
                )
        );

        assertThrows(
                AttributeValidationException.class,
                () -> AttributeValidator.validate(
                        set,
                        AttributeScope.VARIANT,
                        List.of(
                                new AttributeValue(
                                        "unknown",
                                        "value"
                                )
                        )
                )
        );
    }

    @Test
    void shouldRejectDuplicateAttributes() {

        AttributeSet set = attributeSet(
                definition(
                        "ram",
                        AttributeDataType.INTEGER,
                        AttributeScope.VARIANT,
                        true,
                        List.of()
                )
        );

        assertThrows(
                AttributeValidationException.class,
                () -> AttributeValidator.validate(
                        set,
                        AttributeScope.VARIANT,
                        List.of(
                                new AttributeValue("ram", 8),
                                new AttributeValue("ram", 16)
                        )
                )
        );
    }

    @Test
    void shouldRejectWrongAttributeScope() {

        AttributeDefinition ram = definition(
                "ram",
                AttributeDataType.INTEGER,
                AttributeScope.VARIANT,
                true,
                List.of()
        );

        AttributeSet set = attributeSet(ram);

        assertThrows(
                AttributeValidationException.class,
                () -> AttributeValidator.validate(
                        set,
                        AttributeScope.PRODUCT,
                        List.of(
                                new AttributeValue("ram", 8)
                        )
                )
        );
    }

    @Test
    void shouldRejectCrossTenantAttributeDefinition() {

        AttributeDefinition foreign = new AttributeDefinition(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "ram",
                "RAM",
                AttributeDataType.INTEGER,
                AttributeScope.VARIANT,
                true,
                true,
                true,
                false,
                "GB",
                List.of()
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> attributeSet(foreign)
        );
    }

    private AttributeDefinition definition(

            String code,

            AttributeDataType type,

            AttributeScope scope,

            boolean required,

            List<String> allowedValues

    ) {

        return new AttributeDefinition(
                UUID.randomUUID(),
                tenantId,
                code,
                code,
                type,
                scope,
                required,
                true,
                true,
                false,
                null,
                allowedValues
        );
    }

    private AttributeSet attributeSet(
            AttributeDefinition... definitions
    ) {

        return new AttributeSet(
                UUID.randomUUID(),
                tenantId,
                "test_set",
                "Test Attribute Set",
                List.of(definitions)
        );
    }
}