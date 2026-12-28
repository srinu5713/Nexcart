package com.nexcart.pricing_service.infrastructure.persistence.entity;

import jakarta.persistence.*;
import java.util.UUID;
import java.time.Instant;
import java.math.BigDecimal;
import com.nexcart.pricing_service.domain.model.PriceListStatus;

@Entity
@Table(name="price_list_entries")
public class PriceListEntryEntity {
    @Id @Column(name="id") public UUID id;
    @Column(name="tenant_id") public UUID tenantId;
    @Column(name="price_list_id") public UUID priceListId;
    @Column(name="product_id") public UUID productId;
    @Column(name="variant_id") public UUID variantId;
    @Column(name="amount", precision=18, scale=6) public BigDecimal amount;
    @Column(name="valid_from") public Instant validFrom;
    @Column(name="valid_to") public Instant validTo;
    @Column(name="created_at") public Instant createdAt;
    @Column(name="updated_at") public Instant updatedAt;
    @Version @Column(name="version") public long version;
    public PriceListEntryEntity() {}
}
