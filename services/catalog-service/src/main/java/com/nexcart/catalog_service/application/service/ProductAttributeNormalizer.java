package com.nexcart.catalog_service.application.service;

import com.nexcart.catalog_service.domain.attribute.*;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Component
public class ProductAttributeNormalizer {

    public List<AttributeValue> normalize(
            AttributeSet attributeSet,
            AttributeScope scope,
            Map<String, Object> suppliedAttributes
    ) {

        Objects.requireNonNull(attributeSet);
        Objects.requireNonNull(scope);
        Objects.requireNonNull(suppliedAttributes);

        Map<String, AttributeDefinition> definitions =
                attributeSet.definitionsFor(scope)
                        .stream()
                        .collect(Collectors.toMap(
                                AttributeDefinition::code,
                                definition -> definition
                        ));

        List<AttributeValue> normalized = new ArrayList<>();

        for (Map.Entry<String, Object> entry :
                suppliedAttributes.entrySet()) {

            AttributeDefinition definition =
                    definitions.get(entry.getKey());

            if (definition == null) {
                throw new AttributeValidationException(
                        "Unknown attribute: " + entry.getKey()
                );
            }

            Object value = normalizeValue(
                    definition.dataType(),
                    entry.getValue()
            );

            normalized.add(
                    new AttributeValue(entry.getKey(), value)
            );
        }

        return List.copyOf(normalized);
    }

    private Object normalizeValue(
            AttributeDataType dataType,
            Object value
    ) {

        if (value == null) {
            throw new AttributeValidationException(
                    "Attribute value cannot be null"
            );
        }

        try {

            return switch (dataType) {

                case STRING, ENUM -> {

                    if (!(value instanceof String text)) {
                        throw new IllegalArgumentException();
                    }

                    yield text;
                }

                case INTEGER -> {

                    if (!(value instanceof Number number)) {
                        throw new IllegalArgumentException();
                    }

                    yield new BigDecimal(
                            number.toString()
                    ).intValueExact();
                }

                case DECIMAL -> {

                    if (!(value instanceof Number number)) {
                        throw new IllegalArgumentException();
                    }

                    BigDecimal decimal = new BigDecimal(
                            number.toString()
                    );

                    if (decimal.scale() > 100) {
                        throw new IllegalArgumentException();
                    }

                    yield decimal;
                }

                case BOOLEAN -> {

                    if (!(value instanceof Boolean)) {
                        throw new IllegalArgumentException();
                    }

                    yield value;
                }

                case DATE -> {
                    // Values merged from an already normalized set arrive as LocalDate.
                    if (value instanceof LocalDate date) {
                        yield date;
                    }

                    if (!(value instanceof String text)) {
                        throw new IllegalArgumentException();
                    }

                    yield LocalDate.parse(text);
                }
            };

        } catch (IllegalArgumentException | ArithmeticException exception) {

            throw new AttributeValidationException(
                    "Invalid value for attribute type: "
                            + dataType
            );

        } catch (DateTimeParseException exception) {

            throw new AttributeValidationException(
                    "Invalid date format. Expected YYYY-MM-DD"
            );
        }
    }
}