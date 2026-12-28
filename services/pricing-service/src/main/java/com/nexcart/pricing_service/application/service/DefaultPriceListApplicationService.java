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
import java.util.UUID;

@Service
public class DefaultPriceListApplicationService implements PriceListApplicationService {
    private final PriceListRepository lists;
    private final PriceListEntryRepository entries;
    private final Clock clock;

    @Autowired
    public DefaultPriceListApplicationService(PriceListRepository lists, PriceListEntryRepository entries) {
        this(lists, entries, Clock.systemUTC());
    }

    DefaultPriceListApplicationService(PriceListRepository lists, PriceListEntryRepository entries, Clock clock) {
        this.lists = lists;
        this.entries = entries;
        this.clock = clock;
    }

    private PriceList require(UUID tenantId, UUID id) {
        return lists.findByTenantIdAndId(tenantId, id)
            .orElseThrow(() -> new ResourceNotFoundException("Price List not found"));
    }

    @Override @Transactional
    public PriceList create(CreatePriceListCommand c) {
        if (c.code() == null || c.code().isBlank()) throw new IllegalArgumentException("code is required");
        if (lists.existsByTenantIdAndCode(c.tenantId(), c.code()))
            throw new DomainConflictException("Price List code already exists");
        Instant now = clock.instant();
        return lists.save(new PriceList(UUID.randomUUID(), c.tenantId(), c.code(), c.name(),
            c.description(), c.currency(), c.priority(), PriceListStatus.DRAFT, c.validity(), now, now));
    }

    @Override @Transactional
    public PriceList update(UpdatePriceListCommand c) {
        PriceList existing = require(c.tenantId(), c.priceListId());
        return lists.save(existing.updateMetadata(c.name(), c.description(), c.priority(), c.validity(), clock.instant()));
    }

    @Override @Transactional(readOnly = true)
    public PriceList get(GetPriceListQuery q) {
        return require(q.tenantId(), q.priceListId());
    }

    @Override @Transactional(readOnly = true)
    public PageResult<PriceList> list(ListPriceListsQuery q) {
        return PageResult.of(lists.findByTenantIdAndStatus(q.tenantId(), q.status(), q.page(), q.size()),
            q.page(), q.size(), lists.countByTenantIdAndStatus(q.tenantId(), q.status()));
    }

    @Override @Transactional
    public void delete(DeletePriceListCommand c) {
        PriceList list = require(c.tenantId(), c.priceListId());
        list.requireDraft();
        if (entries.existsByTenantIdAndPriceListId(c.tenantId(), c.priceListId()))
            throw new DomainConflictException("Cannot delete a Price List containing entries");
        lists.deleteDraft(c.tenantId(), c.priceListId());
    }

    @Override @Transactional
    public PriceList activate(ActivatePriceListCommand c) {
        return lists.save(require(c.tenantId(), c.priceListId()).activate(clock.instant()));
    }

    @Override @Transactional
    public PriceList archive(ArchivePriceListCommand c) {
        return lists.save(require(c.tenantId(), c.priceListId()).archive(clock.instant()));
    }
}
