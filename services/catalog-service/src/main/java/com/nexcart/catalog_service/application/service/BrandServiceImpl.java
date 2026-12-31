package com.nexcart.catalog_service.application.service;

import com.nexcart.catalog_service.application.command.*;
import com.nexcart.catalog_service.domain.classification.Brand;
import com.nexcart.catalog_service.domain.exception.ResourceNotFoundException;
import com.nexcart.catalog_service.domain.repository.BrandRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
@Service
@Transactional(readOnly=true)
public class BrandServiceImpl implements BrandService {
    private final BrandRepository repository;
    public BrandServiceImpl(BrandRepository repository){this.repository=repository;}
    @Override @Transactional public Brand create(CreateBrandCommand c){
        if(repository.findByCode(c.tenantId(),c.code()).isPresent()) throw new IllegalStateException("Brand code already exists");
        return repository.save(new Brand(UUID.randomUUID(),c.tenantId(),c.code(),c.name(),c.description()));
    }
    @Override @Transactional public Brand update(UpdateBrandCommand c){
        Brand current=repository.findById(c.tenantId(),c.brandId()).orElseThrow(()->new ResourceNotFoundException("Brand not found"));
        String code=c.code()==null?current.code():c.code();
        if(!code.equals(current.code()) && repository.findByCode(c.tenantId(),code).isPresent()) throw new IllegalStateException("Brand code already exists");
        return repository.save(new Brand(current.id(),current.tenantId(),code,c.name()==null?current.name():c.name(),c.description()==null?current.description():c.description()));
    }
    @Override public Optional<Brand> get(UUID t,UUID id){return repository.findById(t,id);}
    @Override public List<Brand> list(UUID t){return repository.findAllByTenantId(t);}
}
