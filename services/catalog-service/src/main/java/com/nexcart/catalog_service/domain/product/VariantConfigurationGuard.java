package com.nexcart.catalog_service.domain.product;

import com.nexcart.catalog_service.domain.attribute.AttributeDefinition;
import com.nexcart.catalog_service.domain.attribute.AttributeScope;
import com.nexcart.catalog_service.domain.attribute.AttributeSet;
import com.nexcart.catalog_service.domain.attribute.AttributeValue;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

public final class VariantConfigurationGuard {

    private VariantConfigurationGuard() {
    }

    public static void ensureUnique(

            AttributeSet attributeSet,

            ProductVariant candidate,

            List<ProductVariant> existingVariants

    ) {

        Objects.requireNonNull(attributeSet);
        Objects.requireNonNull(candidate);
        Objects.requireNonNull(existingVariants);

        if (!attributeSet.tenantId().equals(candidate.tenantId())) {
            throw new IllegalArgumentException(
                    "Candidate belongs to another tenant"
            );
        }

        Set<String> definingCodes =
                attributeSet.definitionsFor(AttributeScope.VARIANT)
                        .stream()
                        .filter(AttributeDefinition::variantDefining)
                        .map(AttributeDefinition::code)
                        .collect(Collectors.toSet());

        if (definingCodes.isEmpty()) {
            return;
        }

        Map<String, Object> candidateConfiguration =
                configuration(candidate, definingCodes);

        if (candidateConfiguration.size() != definingCodes.size()) {
            throw new IllegalArgumentException(
                    "Candidate is missing variant-defining attributes"
            );
        }

        for (ProductVariant existing : existingVariants) {

            Objects.requireNonNull(existing);

            if (!existing.tenantId().equals(candidate.tenantId())
                    || !existing.productId().equals(candidate.productId())) {
                continue;
            }

            if (existing.id().equals(candidate.id())) {
                continue;
            }

            if (existing.status() == VariantStatus.ARCHIVED) {
                continue;
            }

            Map<String, Object> existingConfiguration =
                    configuration(existing, definingCodes);

            if (candidateConfiguration.equals(existingConfiguration)) {
                throw new DuplicateVariantConfigurationException(
                        candidate.productId()
                );
            }
        }
    }

    private static Map<String, Object> configuration(

            ProductVariant variant,

            Set<String> definingCodes

    ) {

        Map<String, Object> configuration = new HashMap<>();

        for (AttributeValue attribute : variant.attributes()) {

            if (definingCodes.contains(attribute.code())) {
                configuration.put(
                        attribute.code(),
                        comparable(attribute.value())
                );
            }
        }

        return Map.copyOf(configuration);
    }

    /**
     * Stored values come back from JSON with different Java types than freshly normalized ones
     * (1.5 as Double, dates as String), so both sides are reduced to one comparable form.
     */
    private static Object comparable(Object value) {

        if (value instanceof Number number) {
            return new BigDecimal(number.toString()).stripTrailingZeros();
        }

        if (value instanceof LocalDate date) {
            return date.toString();
        }

        return value;
    }
}