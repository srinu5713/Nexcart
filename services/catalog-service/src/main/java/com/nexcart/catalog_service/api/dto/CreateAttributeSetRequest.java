package com.nexcart.catalog_service.api.dto;

import com.nexcart.catalog_service.domain.attribute.AttributeDataType;
import com.nexcart.catalog_service.domain.attribute.AttributeScope;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

public record CreateAttributeSetRequest(

        @NotBlank
        @Pattern(regexp = "[a-z][a-z0-9_]*")
        String code,

        @NotBlank
        String name,

        @NotNull
        List<@NotNull @Valid AttributeDefinitionRequest> definitions

) {

    public record AttributeDefinitionRequest(

            @NotBlank
            @Pattern(regexp = "[a-z][a-z0-9_]*")
            String code,

            @NotBlank
            String name,

            @NotNull
            AttributeDataType dataType,

            @NotNull
            AttributeScope scope,

            boolean required,

            boolean searchable,

            boolean filterable,

            boolean variantDefining,

            String unit,

            List<String> allowedValues

    ) {
    }
}
