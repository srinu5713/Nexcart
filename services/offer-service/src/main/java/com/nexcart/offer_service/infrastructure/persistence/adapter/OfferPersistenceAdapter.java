package com.nexcart.offer_service.infrastructure.persistence.adapter;

import com.nexcart.offer_service.domain.model.Offer;
import com.nexcart.offer_service.domain.model.OfferCondition;
import com.nexcart.offer_service.domain.model.OfferStatus;
import com.nexcart.offer_service.domain.repository.OfferRepository;
import com.nexcart.offer_service.domain.repository.PageResult;
import com.nexcart.offer_service.infrastructure.persistence.entity.OfferEntity;
import com.nexcart.offer_service.infrastructure.persistence.repository.JpaOfferRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class OfferPersistenceAdapter implements OfferRepository {

    private final JpaOfferRepository offers;

    public OfferPersistenceAdapter(JpaOfferRepository offers) {
        this.offers = offers;
    }

    @Override
    public Offer save(Offer offer) {
        return offers.saveAndFlush(OfferEntity.from(offer)).toDomain();
    }

    @Override
    public Optional<Offer> findById(UUID tenantId, UUID offerId) {
        return offers.findByTenantIdAndId(tenantId, offerId).map(OfferEntity::toDomain);
    }

    @Override
    public boolean existsOpen(UUID tenantId, UUID sellerId, UUID variantId, OfferCondition condition) {
        return offers.existsByTenantIdAndSellerIdAndVariantIdAndConditionAndStatusNot(
                tenantId, sellerId, variantId, condition, OfferStatus.ARCHIVED);
    }

    @Override
    public PageResult<Offer> findPage(
            UUID tenantId, UUID sellerId, UUID variantId, OfferStatus status, int page, int size) {
        Page<OfferEntity> result = offers.findAll(
                matching(tenantId, sellerId, variantId, status),
                PageRequest.of(page, size, Sort.by("createdAt").descending().and(Sort.by("id"))));
        return new PageResult<>(
                result.map(OfferEntity::toDomain).getContent(), page, size, result.getTotalElements());
    }

    private static Specification<OfferEntity> matching(
            UUID tenantId, UUID sellerId, UUID variantId, OfferStatus status) {
        return (offer, query, builder) -> {
            List<Predicate> conditions = new ArrayList<>();
            conditions.add(builder.equal(offer.get("tenantId"), tenantId));
            if (sellerId != null) {
                conditions.add(builder.equal(offer.get("sellerId"), sellerId));
            }
            if (variantId != null) {
                conditions.add(builder.equal(offer.get("variantId"), variantId));
            }
            if (status != null) {
                conditions.add(builder.equal(offer.get("status"), status));
            }
            return builder.and(conditions.toArray(new Predicate[0]));
        };
    }
}
