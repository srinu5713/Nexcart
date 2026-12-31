package com.nexcart.seller_service.domain.model;

import java.util.Set;

/**
 * The whole lifecycle in one place; anything not listed here is refused. Rules belong to the action,
 * not the resulting status: APPROVE and REINSTATE both lead to ACTIVE, but only APPROVE is a review.
 */
public enum SellerAction {
    SUBMIT(SellerStatus.SUBMITTED, SellerStatus.DRAFT, SellerStatus.REJECTED),
    APPROVE(SellerStatus.ACTIVE, SellerStatus.SUBMITTED),
    REJECT(SellerStatus.REJECTED, SellerStatus.SUBMITTED),
    SUSPEND(SellerStatus.SUSPENDED, SellerStatus.ACTIVE),
    REINSTATE(SellerStatus.ACTIVE, SellerStatus.SUSPENDED),
    CLOSE(SellerStatus.CLOSED, SellerStatus.DRAFT, SellerStatus.SUBMITTED, SellerStatus.ACTIVE,
            SellerStatus.REJECTED, SellerStatus.SUSPENDED);

    private final SellerStatus target;
    private final Set<SellerStatus> allowedFrom;

    SellerAction(SellerStatus target, SellerStatus... allowedFrom) {
        this.target = target;
        this.allowedFrom = Set.of(allowedFrom);
    }

    public SellerStatus target() {
        return target;
    }

    public boolean isAllowedFrom(SellerStatus status) {
        return allowedFrom.contains(status);
    }
}
