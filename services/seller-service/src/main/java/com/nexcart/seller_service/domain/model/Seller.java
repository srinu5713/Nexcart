package com.nexcart.seller_service.domain.model;

import com.nexcart.seller_service.domain.exception.SellerIncompleteException;
import com.nexcart.seller_service.domain.exception.SellerStateException;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/** Immutable: every change returns a new Seller. The version is null until the seller is first saved. */
public record Seller(
        UUID id, UUID tenantId, String code, String displayName, String legalName, String countryCode,
        String contactEmail, String contactPhone, SellerStatus status, Long version,
        Instant createdAt, Instant updatedAt
) {

    private static final Set<String> COUNTRIES = Locale.getISOCountries(Locale.IsoCountryCode.PART1_ALPHA2);

    public Seller {
        Objects.requireNonNull(id);
        Objects.requireNonNull(tenantId);
        Objects.requireNonNull(status);
        Objects.requireNonNull(createdAt);
        Objects.requireNonNull(updatedAt);
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("code is required");
        }
        if (displayName == null || displayName.isBlank()) {
            throw new IllegalArgumentException("displayName cannot be blank");
        }
        if (legalName != null && legalName.isBlank()) {
            throw new IllegalArgumentException("legalName cannot be blank");
        }
        if (countryCode != null && !COUNTRIES.contains(countryCode)) {
            throw new IllegalArgumentException("countryCode is not an ISO 3166-1 country");
        }
        displayName = displayName.trim();
        legalName = legalName == null ? null : legalName.trim();
        contactPhone = contactPhone == null || contactPhone.isBlank() ? null : contactPhone;
    }

    public static Seller createDraft(UUID tenantId, String code, String displayName, String legalName,
                                     String countryCode, String contactEmail, String contactPhone, Instant now) {
        return new Seller(UUID.randomUUID(), tenantId, code, displayName, legalName, countryCode,
                contactEmail, contactPhone, SellerStatus.DRAFT, null, now, now);
    }

    /** Null means "leave unchanged"; an empty phone clears it. */
    public Seller update(String newDisplayName, String newLegalName, String newCountryCode,
                         String newContactEmail, String newContactPhone, Instant now) {
        if (status == SellerStatus.SUBMITTED || status == SellerStatus.CLOSED) {
            throw new SellerStateException("A " + status + " seller cannot be edited");
        }
        boolean reviewed = status == SellerStatus.ACTIVE || status == SellerStatus.SUSPENDED;
        if (reviewed && (changes(legalName, newLegalName) || changes(countryCode, newCountryCode))) {
            throw new SellerStateException("legalName and countryCode were reviewed and can no longer change");
        }
        return new Seller(id, tenantId, code,
                newDisplayName == null ? displayName : newDisplayName,
                newLegalName == null ? legalName : newLegalName,
                newCountryCode == null ? countryCode : newCountryCode,
                newContactEmail == null ? contactEmail : newContactEmail,
                newContactPhone == null ? contactPhone : newContactPhone,
                status, version, createdAt, now);
    }

    public Seller perform(SellerAction action, Instant now) {
        if (!action.isAllowedFrom(status)) {
            throw new SellerStateException(action + " is not possible for a " + status + " seller");
        }
        if (action == SellerAction.SUBMIT) {
            requireComplete();
        }
        return new Seller(id, tenantId, code, displayName, legalName, countryCode,
                contactEmail, contactPhone, action.target(), version, createdAt, now);
    }

    private void requireComplete() {
        List<String> missing = new ArrayList<>();
        if (legalName == null) {
            missing.add("legalName");
        }
        if (countryCode == null) {
            missing.add("countryCode");
        }
        if (contactEmail == null) {
            missing.add("contactEmail");
        }
        if (!missing.isEmpty()) {
            throw new SellerIncompleteException("Missing before submission: " + String.join(", ", missing));
        }
    }

    private static boolean changes(String current, String requested) {
        return requested != null && !requested.trim().equals(current);
    }
}
