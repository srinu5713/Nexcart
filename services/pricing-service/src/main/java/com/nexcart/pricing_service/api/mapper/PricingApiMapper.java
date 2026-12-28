package com.nexcart.pricing_service.api.mapper;

import com.nexcart.pricing_service.domain.model.*;
import com.nexcart.pricing_service.application.service.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import org.springframework.stereotype.Component;

/** Maps domain results to contract-generated DTOs. Never edit generated sources. */
@Component
public class PricingApiMapper {
    private static OffsetDateTime utc(Instant instant) {
        return instant == null ? null : OffsetDateTime.ofInstant(instant, ZoneOffset.UTC);
    }

    public com.nexcart.pricing_service.generated.pricelists.model.PriceListResponse priceList(PriceList p) {
        var dto = new com.nexcart.pricing_service.generated.pricelists.model.PriceListResponse();
        dto.setId(p.id()); dto.setTenantId(p.tenantId()); dto.setCode(p.code());
        dto.setName(p.name()); dto.setDescription(p.description()); dto.setCurrency(p.currency());
        dto.setPriority(p.priority());
        dto.setStatus(com.nexcart.pricing_service.generated.pricelists.model.PriceListStatus.fromValue(p.status().name()));
        dto.setValidFrom(utc(p.validity().validFrom())); dto.setValidTo(utc(p.validity().validTo()));
        dto.setCreatedAt(utc(p.createdAt())); dto.setUpdatedAt(utc(p.updatedAt()));
        return dto;
    }

    public com.nexcart.pricing_service.generated.pricelists.model.PriceListPage priceLists(PageResult<PriceList> page) {
        var dto = new com.nexcart.pricing_service.generated.pricelists.model.PriceListPage();
        dto.setContent(page.content().stream().map(this::priceList).toList());
        dto.setPage(page.page()); dto.setSize(page.size()); dto.setTotalElements(page.totalElements());
        dto.setTotalPages(Math.toIntExact(page.totalPages()));
        return dto;
    }

    public com.nexcart.pricing_service.generated.entries.model.PriceListEntryResponse entry(PriceListEntry p) {
        var dto = new com.nexcart.pricing_service.generated.entries.model.PriceListEntryResponse();
        dto.setId(p.id()); dto.setTenantId(p.tenantId()); dto.setPriceListId(p.priceListId());
        dto.setProductId(p.target().productId()); dto.setVariantId(p.target().variantId());
        dto.setAmount(p.price().amount().toPlainString()); dto.setCurrency(p.price().currency());
        dto.setValidFrom(utc(p.validity().validFrom())); dto.setValidTo(utc(p.validity().validTo()));
        dto.setCreatedAt(utc(p.createdAt())); dto.setUpdatedAt(utc(p.updatedAt()));
        return dto;
    }

    public com.nexcart.pricing_service.generated.entries.model.PriceListEntryPage entries(PageResult<PriceListEntry> page) {
        var dto = new com.nexcart.pricing_service.generated.entries.model.PriceListEntryPage();
        dto.setContent(page.content().stream().map(this::entry).toList());
        dto.setPage(page.page()); dto.setSize(page.size()); dto.setTotalElements(page.totalElements());
        dto.setTotalPages(Math.toIntExact(page.totalPages()));
        return dto;
    }

    public com.nexcart.pricing_service.generated.resolution.model.ResolvedPriceResponse resolved(ResolvedPrice p) {
        var dto = new com.nexcart.pricing_service.generated.resolution.model.ResolvedPriceResponse();
        dto.setProductId(p.target().productId()); dto.setVariantId(p.target().variantId());
        dto.setCurrency(p.price().currency()); dto.setAmount(p.price().amount().toPlainString());
        dto.setPriceListId(p.priceListId()); dto.setPriceListEntryId(p.entryId());
        dto.setPriceListCode(p.priceListCode()); dto.setResolvedAt(utc(p.resolvedAt()));
        dto.setValidFrom(utc(p.validity().validFrom())); dto.setValidTo(utc(p.validity().validTo()));
        return dto;
    }

    public com.nexcart.pricing_service.generated.resolution.model.BulkResolvePriceResponse bulk(List<BulkResolutionResult> results) {
        var dto = new com.nexcart.pricing_service.generated.resolution.model.BulkResolvePriceResponse();
        dto.setResults(results.stream().map(this::bulkItem).toList());
        return dto;
    }

    private com.nexcart.pricing_service.generated.resolution.model.BulkPriceResult bulkItem(BulkResolutionResult r) {
        var dto = new com.nexcart.pricing_service.generated.resolution.model.BulkPriceResult();
        dto.setProductId(r.item().target().productId()); dto.setVariantId(r.item().target().variantId());
        dto.setStatus(com.nexcart.pricing_service.generated.resolution.model.BulkPriceResult.StatusEnum.fromValue(r.status().name()));
        if (r.price() != null) dto.setPrice(resolved(r.price()));
        if (r.errorCode() != null) {
            var error = new com.nexcart.pricing_service.generated.resolution.model.ErrorResponse();
            error.setCode(r.errorCode()); error.setMessage(r.message()); dto.setError(error);
        }
        return dto;
    }

    public static BigDecimal decimal(String value) { return new BigDecimal(value); }
    public static Instant instant(OffsetDateTime value) { return value == null ? null : value.toInstant(); }
}
