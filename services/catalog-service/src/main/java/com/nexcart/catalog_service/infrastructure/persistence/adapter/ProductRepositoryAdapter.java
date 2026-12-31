package com.nexcart.catalog_service.infrastructure.persistence.adapter;

import com.nexcart.catalog_service.domain.product.Product;
import com.nexcart.catalog_service.domain.repository.ProductRepository;

import com.nexcart.catalog_service.infrastructure.persistence.mapper.ProductPersistenceMapper;
import com.nexcart.catalog_service.infrastructure.persistence.repository.ProductJpaRepository;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class ProductRepositoryAdapter implements ProductRepository {

    private final ProductJpaRepository jpaRepository;

    private final ProductPersistenceMapper mapper;

    public ProductRepositoryAdapter(
            ProductJpaRepository jpaRepository,
            ProductPersistenceMapper mapper
    ) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Product save(Product product) {

        return mapper.toDomain(
                jpaRepository.saveAndFlush(
                        mapper.toEntity(product)
                )
        );
    }

    @Override
    public Optional<Product> findById(
            UUID tenantId,
            UUID productId
    ) {

        return jpaRepository
                .findByTenantIdAndId(tenantId, productId)
                .map(mapper::toDomain);
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public Optional<Product> findByIdForShare(
            UUID tenantId,
            UUID productId
    ) {
        return jpaRepository
                .findWithShareLockByTenantIdAndId(tenantId, productId)
                .map(mapper::toDomain);
    }

    @Override
    public List<Product> findAllByTenantId(UUID tenantId) {

        return jpaRepository
                .findAllByTenantIdOrderByCreatedAtDescIdAsc(tenantId)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public boolean existsByTenantIdAndSlug(
            UUID tenantId,
            String slug
    ) {

        return jpaRepository.existsByTenantIdAndSlug(
                tenantId,
                slug
        );
    }
}