package com.nexcart.pricing_service.application.service;

import com.nexcart.pricing_service.application.command.*;
import com.nexcart.pricing_service.domain.exception.*;
import com.nexcart.pricing_service.domain.model.*;
import com.nexcart.pricing_service.domain.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Currency;
import java.util.List;
import java.util.Objects;

@Service
public class DefaultPriceResolutionApplicationService implements PriceResolutionApplicationService {
    private final PriceListRepository lists;
    private final PriceListEntryRepository entries;
    private final Clock clock;

    @Autowired
    public DefaultPriceResolutionApplicationService(PriceListRepository lists, PriceListEntryRepository entries) {
        this(lists, entries, Clock.systemUTC());
    }

    DefaultPriceResolutionApplicationService(PriceListRepository lists, PriceListEntryRepository entries, Clock clock) {
        this.lists = lists;
        this.entries = entries;
        this.clock = clock;
    }

    private record Candidate(PriceList list, PriceListEntry entry, int specificity) {}

    private static void validate(ResolvePriceQuery q) {
        Objects.requireNonNull(q.tenantId(), "tenantId");
        Objects.requireNonNull(q.target(), "target");
        if (q.currency() == null || !q.currency().matches("[A-Z]{3}"))
            throw new IllegalArgumentException("currency must be a three-letter uppercase ISO code");
        Currency.getInstance(q.currency());
    }

    @Override
    @Transactional(readOnly = true)
    public ResolvedPrice resolve(ResolvePriceQuery q) {
        validate(q);
        Instant effective = q.effectiveAt() == null ? clock.instant() : q.effectiveAt();
        List<Candidate> candidates = new ArrayList<>();
        for (PriceList list : lists.findActiveByTenantIdAndCurrency(q.tenantId(), q.currency())) {
            if (!list.validity().contains(effective)) continue;
            for (PriceListEntry entry : entries.findByTenantIdAndPriceListIdAndProductId(
                    q.tenantId(), list.id(), q.target().productId())) {
                if (!entry.validity().contains(effective)) continue;
                int specificity;
                if (q.target().variantId() != null && q.target().variantId().equals(entry.target().variantId())) {
                    specificity = 1;
                } else if (entry.target().variantId() == null) {
                    specificity = 0;
                } else {
                    continue;
                }
                candidates.add(new Candidate(list, entry, specificity));
            }
        }
        if (candidates.isEmpty()) throw new ResourceNotFoundException("No applicable price found");
        candidates.sort(Comparator.comparingInt(Candidate::specificity).reversed()
            .thenComparingInt(c -> c.list().priority()));
        Candidate best = candidates.getFirst();
        if (candidates.size() > 1) {
            Candidate next = candidates.get(1);
            if (next.specificity() == best.specificity() && next.list().priority() == best.list().priority())
                throw new DomainConflictException("Ambiguous prices at equal specificity and priority");
        }
        return new ResolvedPrice(best.list().id(), best.entry().id(), best.list().code(),
            best.entry().target(), best.entry().price(), effective, best.entry().validity());
    }

    @Override
    @Transactional(readOnly = true)
    public List<BulkResolutionResult> resolveBulk(ResolvePricesBulkQuery q) {
        List<BulkResolutionResult> results = new ArrayList<>(q.items().size());
        for (ResolvePriceItem item : q.items()) {
            try {
                ResolvedPrice price = resolve(new ResolvePriceQuery(q.tenantId(), item.target(),
                    item.currency(), item.effectiveAt()));
                results.add(BulkResolutionResult.resolved(item, price));
            } catch (ResourceNotFoundException ex) {
                results.add(BulkResolutionResult.failed(item, BulkResolutionResult.Status.NOT_FOUND, ex.getMessage()));
            } catch (DomainConflictException ex) {
                results.add(BulkResolutionResult.failed(item, BulkResolutionResult.Status.CONFLICT, ex.getMessage()));
            }
        }
        return List.copyOf(results);
    }
}
