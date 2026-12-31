package com.nexcart.inventory_service.domain.repository;

import java.util.Optional;

public interface IdempotencyRepository {

    record StoredResponse(String requestHash, String body) {
    }

    /**
     * Claims the key for the current transaction. If another transaction holds it, waits for that
     * one to finish. Returns false when the key was already used successfully.
     */
    boolean claim(String tenantId, String operation, String key, String requestHash);

    void complete(String tenantId, String operation, String key, String responseBody);

    Optional<StoredResponse> find(String tenantId, String operation, String key);
}
