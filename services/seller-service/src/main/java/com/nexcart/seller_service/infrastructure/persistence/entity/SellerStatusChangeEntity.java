package com.nexcart.seller_service.infrastructure.persistence.entity;

import com.nexcart.seller_service.domain.model.SellerStatus;
import com.nexcart.seller_service.domain.model.SellerStatusChange;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.Immutable;

import java.time.Instant;
import java.util.UUID;

@Entity
@Immutable
@Table(name = "seller_status_changes")
public class SellerStatusChangeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(name = "seller_id", nullable = false)
    private UUID sellerId;

    @Enumerated(EnumType.STRING)
    @Column(name = "from_status", length = 16)
    private SellerStatus fromStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "to_status", nullable = false, length = 16)
    private SellerStatus toStatus;

    @Column(length = 500)
    private String reason;

    @Column(name = "changed_at", nullable = false)
    private Instant changedAt;

    protected SellerStatusChangeEntity() {
    }

    public SellerStatusChangeEntity(UUID tenantId, UUID sellerId, SellerStatusChange change) {
        this.tenantId = tenantId;
        this.sellerId = sellerId;
        this.fromStatus = change.fromStatus();
        this.toStatus = change.toStatus();
        this.reason = change.reason();
        this.changedAt = change.changedAt();
    }

    public SellerStatusChange toDomain() {
        return new SellerStatusChange(fromStatus, toStatus, reason, changedAt);
    }
}
