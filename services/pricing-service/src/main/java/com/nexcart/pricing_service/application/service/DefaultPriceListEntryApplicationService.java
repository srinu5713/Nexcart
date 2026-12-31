package com.nexcart.pricing_service.application.service;

import com.nexcart.pricing_service.application.command.*;
import com.nexcart.pricing_service.domain.exception.ResourceNotFoundException;
import com.nexcart.pricing_service.domain.model.*;
import com.nexcart.pricing_service.domain.policy.PriceEntryOverlapPolicy;
import com.nexcart.pricing_service.domain.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Clock;
import java.time.Instant;
import java.util.UUID;

@Service
public class DefaultPriceListEntryApplicationService implements PriceListEntryApplicationService {
    private final PriceListRepository lists;
    private final PriceListEntryRepository entries;
    private final Clock clock;

    @Autowired
    public DefaultPriceListEntryApplicationService(PriceListRepository lists, PriceListEntryRepository entries) {
        this(lists, entries, Clock.systemUTC());
    }
    DefaultPriceListEntryApplicationService(PriceListRepository lists, PriceListEntryRepository entries, Clock clock) {
        this.lists = lists; this.entries = entries; this.clock = clock;
    }
    private PriceList parent(UUID tenant, UUID listId) {
        return lists.findByTenantIdAndId(tenant, listId)
            .orElseThrow(() -> new ResourceNotFoundException("Price List not found"));
    }
    /** Locks the parent so it cannot leave DRAFT before this entry change commits. */
    private PriceList lockedDraftParent(UUID tenant, UUID listId) {
        PriceList list = lists.findByTenantIdAndIdForShare(tenant, listId)
            .orElseThrow(() -> new ResourceNotFoundException("Price List not found"));
        list.requireDraft();
        return list;
    }

    private PriceListEntry require(UUID tenant, UUID listId, UUID entryId) {
        return entries.findByTenantIdAndPriceListIdAndId(tenant, listId, entryId)
            .orElseThrow(() -> new ResourceNotFoundException("Price List Entry not found"));
    }
    @Override @Transactional
    public PriceListEntry create(CreatePriceListEntryCommand c) {
        PriceList list = lockedDraftParent(c.tenantId(), c.priceListId());
        Money money = new Money(c.amount(), list.currency());
        PriceEntryOverlapPolicy.rejectOverlap(
            entries.findByTenantIdAndPriceListIdAndProductId(c.tenantId(), c.priceListId(), c.target().productId()),
            c.target(), c.validity(), null);
        Instant now = clock.instant();
        return entries.save(new PriceListEntry(UUID.randomUUID(), c.tenantId(), c.priceListId(), c.target(), money, c.validity(), now, now));
    }
    @Override @Transactional
    public PriceListEntry update(UpdatePriceListEntryCommand c) {
        PriceList list = lockedDraftParent(c.tenantId(), c.priceListId());
        PriceListEntry existing = require(c.tenantId(), c.priceListId(), c.entryId());
        PriceEntryOverlapPolicy.rejectOverlap(
            entries.findByTenantIdAndPriceListIdAndProductId(c.tenantId(), c.priceListId(), existing.target().productId()),
            existing.target(), c.validity(), existing.id());
        return entries.save(existing.update(new Money(c.amount(), list.currency()), c.validity(), clock.instant()));
    }
    @Override @Transactional(readOnly = true)
    public PriceListEntry get(GetPriceListEntryQuery q) {
        parent(q.tenantId(), q.priceListId());
        return require(q.tenantId(), q.priceListId(), q.entryId());
    }
    @Override @Transactional(readOnly = true)
    public PageResult<PriceListEntry> list(ListPriceListEntriesQuery q) {
        parent(q.tenantId(), q.priceListId());
        return PageResult.of(entries.findByTenantIdAndPriceListId(q.tenantId(), q.priceListId(), q.productId(), q.variantId(), q.page(), q.size()),
            q.page(), q.size(), entries.countByTenantIdAndPriceListId(q.tenantId(), q.priceListId(), q.productId(), q.variantId()));
    }
    @Override @Transactional
    public void delete(DeletePriceListEntryCommand c) {
        lockedDraftParent(c.tenantId(), c.priceListId());
        require(c.tenantId(), c.priceListId(), c.entryId());
        entries.deleteByTenantIdAndPriceListIdAndId(c.tenantId(), c.priceListId(), c.entryId());
    }
}
