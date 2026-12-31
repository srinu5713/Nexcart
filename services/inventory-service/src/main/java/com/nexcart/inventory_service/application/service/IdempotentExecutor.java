package com.nexcart.inventory_service.application.service;

import com.nexcart.inventory_service.domain.exception.StateConflictException;
import com.nexcart.inventory_service.domain.repository.IdempotencyRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.function.Supplier;

/**
 * Runs a stock change once per idempotency key. The key is stored in the same transaction as the
 * change, so a retry either sees both (and gets the original result) or neither.
 */
@Component
public class IdempotentExecutor {

    private final IdempotencyRepository keys;
    private final ObjectMapper json;

    public IdempotentExecutor(IdempotencyRepository keys, ObjectMapper json) {
        this.keys = keys;
        this.json = json;
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public <T> T run(String tenantId, String operation, String key, Object request, Class<T> type, Supplier<T> work) {
        String hash = sha256(json.writeValueAsString(request));

        if (keys.claim(tenantId, operation, key, hash)) {
            T result = work.get();
            keys.complete(tenantId, operation, key, json.writeValueAsString(result));
            return result;
        }

        var stored = keys.find(tenantId, operation, key).orElseThrow();
        if (!stored.requestHash().equals(hash)) {
            throw new StateConflictException("Idempotency-Key was already used with a different request");
        }
        return json.readValue(stored.body(), type);
    }

    private static String sha256(String text) {
        try {
            return HexFormat.of().formatHex(
                    MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(exception);
        }
    }
}
