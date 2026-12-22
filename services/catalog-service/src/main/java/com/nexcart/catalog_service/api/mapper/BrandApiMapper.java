package com.nexcart.catalog_service.api.mapper;

import com.nexcart.catalog_service.domain.classification.Brand;
import com.nexcart.catalog_service.generated.brands.model.*;
import com.nexcart.catalog_service.application.command.*;

import java.util.*;

import org.springframework.stereotype.Component;

@Component
public class BrandApiMapper {
    public CreateBrandCommand create(UUID t, CreateBrandRequest r) {
        return new CreateBrandCommand(t, r.getCode(), r.getName(), r.getDescription());
    }

    public UpdateBrandCommand update(UUID t, UUID id, UpdateBrandRequest r) {
        return new UpdateBrandCommand(t, id, r.getCode(), r.getName(), r.getDescription());
    }

    public BrandResponse response(Brand d) {
        BrandResponse r = new BrandResponse();
        r.setId(d.id());
        r.setTenantId(d.tenantId());
        r.setCode(d.code());
        r.setName(d.name());
        r.setDescription(d.description());
        return r;
    }
}
