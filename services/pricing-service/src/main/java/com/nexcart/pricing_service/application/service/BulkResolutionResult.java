package com.nexcart.pricing_service.application.service;
import com.nexcart.pricing_service.application.command.ResolvePriceItem;
import com.nexcart.pricing_service.domain.model.ResolvedPrice;
public record BulkResolutionResult(ResolvePriceItem item, Status status, ResolvedPrice price, String errorCode, String message) {
    public enum Status { RESOLVED, NOT_FOUND, CONFLICT }
    public static BulkResolutionResult resolved(ResolvePriceItem item, ResolvedPrice price) {
        return new BulkResolutionResult(item, Status.RESOLVED, price, null, null);
    }
    public static BulkResolutionResult failed(ResolvePriceItem item, Status status, String message) {
        return new BulkResolutionResult(item, status, null, status.name(), message);
    }
}
