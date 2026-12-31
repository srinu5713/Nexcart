package com.nexcart.inventory_service.infrastructure.persistence.adapter;

import com.nexcart.inventory_service.domain.repository.IdempotencyRepository;
import com.nexcart.inventory_service.infrastructure.persistence.entity.InventoryIdempotencyId;
import com.nexcart.inventory_service.infrastructure.persistence.repository.JpaInventoryIdempotencyRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/** Joins the caller's transaction: if the work rolls back, so does the key, and it can be retried. */
@Repository
@Transactional(propagation = Propagation.MANDATORY)
public class IdempotencyPersistenceAdapter implements IdempotencyRepository {

    private final JpaInventoryIdempotencyRepository repository;

    public IdempotencyPersistenceAdapter(JpaInventoryIdempotencyRepository repository) {
        this.repository = repository;
    }

    @Override
    public boolean claim(String tenantId, String operation, String key, String requestHash) {
        return repository.insertIfAbsent(tenantId, operation, key, requestHash) == 1;
    }

    @Override
    public void complete(String tenantId, String operation, String key, String responseBody) {
        repository.findById(new InventoryIdempotencyId(tenantId, operation, key))
                .orElseThrow()
                .setResponseBody(responseBody);
    }

    @Override
    public Optional<StoredResponse> find(String tenantId, String operation, String key) {
        return repository.findById(new InventoryIdempotencyId(tenantId, operation, key))
                .map(row -> new StoredResponse(row.getRequestHash(), row.getResponseBody()));
    }
}
