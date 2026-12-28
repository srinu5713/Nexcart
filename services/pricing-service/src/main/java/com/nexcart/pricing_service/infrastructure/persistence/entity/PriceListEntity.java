package com.nexcart.pricing_service.infrastructure.persistence.entity;

import jakarta.persistence.*;
import java.util.UUID;
import java.time.Instant;
import java.math.BigDecimal;
import com.nexcart.pricing_service.domain.model.PriceListStatus;

@Entity
@Table(name="price_lists")
public class PriceListEntity {
    @Id @Column(name="id") public UUID id;
    @Column(name="tenant_id") public UUID tenantId;
    @Column(name="code") public String code;
    @Column(name="name") public String name;
    @Column(name="description") public String description;
    @Column(name="currency") public String currency;
    @Column(name="priority") public int priority;
    @Enumerated(EnumType.STRING) @Column(name="status") public PriceListStatus status;
    @Column(name="valid_from") public Instant validFrom;
    @Column(name="valid_to") public Instant validTo;
    @Column(name="created_at") public Instant createdAt;
    @Column(name="updated_at") public Instant updatedAt;
    @Version @Column(name="version") public long version;
    public PriceListEntity() {}
}
