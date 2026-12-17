package com.nexcart.catalog_service.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Map;
import java.util.UUID;

public record CreateProductRequest(

        @NotNull
        UUID attributeSetId,

        @NotBlank
        @Size(max = 255)
        String name,

        @NotBlank
        @Size(max = 255)
        String slug,

        String shortDescription,

        String description,

        UUID brandId,

        @NotNull
        Map<String, Object> attributes

) {
}