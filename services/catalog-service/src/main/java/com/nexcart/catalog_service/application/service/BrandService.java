package com.nexcart.catalog_service.application.service;

import com.nexcart.catalog_service.application.command.*;
import com.nexcart.catalog_service.domain.classification.Brand;
import java.util.*;
public interface BrandService {
    Brand create(CreateBrandCommand command);
    Brand update(UpdateBrandCommand command);
    Optional<Brand> get(UUID tenantId,UUID brandId);
    List<Brand> list(UUID tenantId);
}
