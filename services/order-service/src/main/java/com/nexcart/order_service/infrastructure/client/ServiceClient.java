package com.nexcart.order_service.infrastructure.client;

import com.nexcart.order_service.domain.exception.DependencyUnavailableException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.io.IOException;
import java.net.http.HttpClient;
import java.time.Duration;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;

/**
 * Calls one other Nexcart service. Success, 404, 409 and 422 are answers; everything else, including a
 * refused login or an incomplete body, is reported as unavailable.
 */
class ServiceClient {

    /** value is null unless the call succeeded. */
    record Answer<T>(int status, T value) {

        boolean succeeded() {
            return status < 300;
        }
    }

    private static final Logger log = LoggerFactory.getLogger(ServiceClient.class);
    private static final Set<Integer> REFUSALS = Set.of(404, 409, 422);

    private final String service;
    private final RestClient client;

    ServiceClient(String service, String baseUrl, Duration connectTimeout, Duration readTimeout) {
        this.service = service;
        var requests = new JdkClientHttpRequestFactory(
                HttpClient.newBuilder().connectTimeout(connectTimeout).build());
        requests.setReadTimeout(readTimeout);
        this.client = RestClient.builder().baseUrl(baseUrl).requestFactory(requests).build();
    }

    <T, R> Answer<R> get(UUID tenantId, Class<T> type, Function<T, R> convert, String path, Object... variables) {
        return send(HttpMethod.GET, tenantId, null, null, type, convert, path, variables);
    }

    /** idempotencyKey and body may be null. convert should throw if a needed field is missing or wrong. */
    <T, R> Answer<R> send(HttpMethod method, UUID tenantId, UUID idempotencyKey, Object body,
                          Class<T> type, Function<T, R> convert, String path, Object... variables) {
        try {
            var request = client.method(method).uri(path, variables).header("X-Tenant-Id", tenantId.toString());
            if (idempotencyKey != null) {
                request.header("Idempotency-Key", idempotencyKey.toString());
            }
            if (body != null) {
                request.contentType(MediaType.APPLICATION_JSON).body(body);
            }
            return request.exchange((sent, response) -> {
                int status = response.getStatusCode().value();
                if (REFUSALS.contains(status)) {
                    return new Answer<>(status, null);
                }
                if (!response.getStatusCode().is2xxSuccessful()) {
                    throw new IOException("HTTP " + status);
                }
                return new Answer<>(status, convert.apply(status == 204 ? null : response.bodyTo(type)));
            });
        } catch (RestClientException | NullPointerException | IllegalArgumentException exception) {
            // Without the exception's own message: it contains the URL, and a cart ID is a secret.
            Throwable reason = exception.getCause() == null ? exception : exception.getCause();
            log.warn("{} gave no usable answer: {}", service,
                    reason instanceof IOException ? reason.toString() : reason.getClass().getSimpleName());
            throw unavailable(exception);
        }
    }

    DependencyUnavailableException unavailable(Throwable cause) {
        return new DependencyUnavailableException(service, cause);
    }
}
