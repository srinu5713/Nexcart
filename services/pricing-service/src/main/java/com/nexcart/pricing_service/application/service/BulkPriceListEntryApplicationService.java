package com.nexcart.pricing_service.application.service;

import com.nexcart.pricing_service.application.command.*;
import com.nexcart.pricing_service.domain.exception.ResourceNotFoundException;
import com.nexcart.pricing_service.domain.model.*;
import com.nexcart.pricing_service.domain.policy.BulkEntryPolicy;
import com.nexcart.pricing_service.domain.repository.PriceListRepository;
import com.nexcart.pricing_service.domain.repository.PriceListEntryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class BulkPriceListEntryApplicationService {
    public record CreateItem(PriceTarget target, BigDecimal amount, ValidityWindow validity) {}
    public record UpdateItem(UUID entryId, BigDecimal amount, ValidityWindow validity) {}

    private final PriceListRepository lists;
    private final PriceListEntryRepository repository;
    private final PriceListEntryApplicationService entries;

    public BulkPriceListEntryApplicationService(PriceListRepository lists,
            PriceListEntryRepository repository, PriceListEntryApplicationService entries) {
        this.lists = lists;
        this.repository = repository;
        this.entries = entries;
    }

    private PriceList requireDraft(UUID tenantId, UUID listId) {
        PriceList list = lists.findByTenantIdAndIdForShare(tenantId, listId)
            .orElseThrow(() -> new ResourceNotFoundException("Price List not found"));
        list.requireDraft();
        return list;
    }

    @Transactional
    public List<PriceListEntry> create(UUID tenantId, UUID listId, List<CreateItem> items) {
        BulkEntryPolicy.validateSize(items);
        PriceList list = requireDraft(tenantId, listId);
        for (CreateItem item : items) {
            new Money(item.amount(), list.currency());
            if (item.target() == null || item.validity() == null)
                throw new IllegalArgumentException("target and validity are required");
        }
        BulkEntryPolicy.rejectInternalOverlaps(items.stream()
            .map(i -> new BulkEntryPolicy.ProposedPrice(i.target(), i.validity())).toList());
        List<PriceListEntry> created = new ArrayList<>(items.size());
        for (CreateItem item : items) {
            created.add(entries.create(new CreatePriceListEntryCommand(
                tenantId, listId, item.target(), item.amount(), item.validity())));
        }
        return List.copyOf(created);
    }

    @Transactional
    public List<PriceListEntry> update(UUID tenantId, UUID listId, List<UpdateItem> items) {
        BulkEntryPolicy.validateSize(items);
        PriceList list = requireDraft(tenantId, listId);
        BulkEntryPolicy.rejectDuplicateIds(items.stream().map(UpdateItem::entryId).toList());
        // Preload and validate all requested entries before mutating any of them.
        List<PriceListEntry> existing = new ArrayList<>(items.size());
        for (UpdateItem item : items) {
            new Money(item.amount(), list.currency());
            if (item.validity() == null) throw new IllegalArgumentException("validity is required");
            existing.add(repository.findByTenantIdAndPriceListIdAndId(tenantId, listId, item.entryId())
                .orElseThrow(() -> new ResourceNotFoundException("Price List Entry not found")));
        }
        List<BulkEntryPolicy.ProposedPrice> proposals = new ArrayList<>(items.size());
        for (int i = 0; i < items.size(); i++)
            proposals.add(new BulkEntryPolicy.ProposedPrice(existing.get(i).target(), items.get(i).validity()));
        BulkEntryPolicy.rejectInternalOverlaps(proposals);
        List<PriceListEntry> updated = new ArrayList<>(items.size());
        for (UpdateItem item : items) {
            updated.add(entries.update(new UpdatePriceListEntryCommand(
                tenantId, listId, item.entryId(), item.amount(), item.validity())));
        }
        return List.copyOf(updated);
    }
}
