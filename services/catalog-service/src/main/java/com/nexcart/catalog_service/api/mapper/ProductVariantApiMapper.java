package com.nexcart.catalog_service.api.mapper;

import com.nexcart.catalog_service.application.command.*;
import com.nexcart.catalog_service.domain.product.ProductVariant;
import com.nexcart.catalog_service.domain.attribute.AttributeValue;
import com.nexcart.catalog_service.generated.variants.model.*;
import org.springframework.stereotype.Component;

import java.time.*;
import java.util.*;

@Component
public class ProductVariantApiMapper {
    public CreateVariantCommand create(UUID t, UUID p, CreateVariantRequest r) {
        return new CreateVariantCommand(t, p, r.getSku(), r.getName(), r.getAttributes());
    }

    public UpdateVariantCommand update(UUID t, UUID p, UUID v, UpdateVariantRequest r) {
        return new UpdateVariantCommand(t, p, v, r.getSku(), r.getName(), r.getAttributes());
    }

    public VariantResponse response(ProductVariant d) {
        VariantResponse r = new VariantResponse();
        r.setId(d.id());
        r.setTenantId(d.tenantId());
        r.setProductId(d.productId());
        r.setSku(d.sku());
        r.setName(d.name());
        Map<String, Object> attrs = new LinkedHashMap<>();
        for (AttributeValue a : d.attributes()) attrs.put(a.code(), a.value());
        r.setAttributes(attrs);
        r.setStatus(VariantResponse.StatusEnum.valueOf(d.status().name()));
        r.setCreatedAt(OffsetDateTime.ofInstant(d.createdAt(), ZoneOffset.UTC));
        r.setUpdatedAt(OffsetDateTime.ofInstant(d.updatedAt(), ZoneOffset.UTC));
        return r;
    }
}
