package com.nexcart.offer_service.domain.model;

import java.util.Set;

/** The whole lifecycle in one place; anything not listed here is refused. */
public enum OfferAction {
    PUBLISH(OfferStatus.PUBLISHED, OfferStatus.DRAFT, OfferStatus.PAUSED),
    PAUSE(OfferStatus.PAUSED, OfferStatus.PUBLISHED),
    ARCHIVE(OfferStatus.ARCHIVED, OfferStatus.DRAFT, OfferStatus.PUBLISHED, OfferStatus.PAUSED);

    private final OfferStatus target;
    private final Set<OfferStatus> allowedFrom;

    OfferAction(OfferStatus target, OfferStatus... allowedFrom) {
        this.target = target;
        this.allowedFrom = Set.of(allowedFrom);
    }

    public OfferStatus target() {
        return target;
    }

    public boolean isAllowedFrom(OfferStatus status) {
        return allowedFrom.contains(status);
    }
}
