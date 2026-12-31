package com.nexcart.cart_service.infrastructure.client;

import com.nexcart.cart_service.domain.exception.DependencyUnavailableException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;

/**
 * Reads from one other Nexcart service. Only 404 means "does not exist"; every other failure,
 * including a refused login or an incomplete answer, is reported as unavailable. The number of
 * parallel calls is limited: a few large carts would otherwise flood a service with hundreds.
 */
class ServiceReader {

    private static final Logger log = LoggerFactory.getLogger(ServiceReader.class);

    private final String service;
    private final RestClient client;
    private final Semaphore slots;
    private final Duration slotTimeout;

    ServiceReader(String service, String baseUrl, Duration connectTimeout, Duration readTimeout,
                  int maxParallelCalls) {
        this.service = service;
        this.slots = new Semaphore(maxParallelCalls, true);
        this.slotTimeout = connectTimeout;
        var requests = new JdkClientHttpRequestFactory(
                HttpClient.newBuilder().connectTimeout(connectTimeout).build());
        requests.setReadTimeout(readTimeout);
        this.client = RestClient.builder().baseUrl(baseUrl).requestFactory(requests).build();
    }

    /** convert should throw if a needed field is missing or wrong; see the exceptions caught below. */
    <T, R> Optional<R> get(UUID tenantId, Class<T> type, Function<T, R> convert, String path, Object... variables) {
        takeSlot();
        try {
            T body = client.get()
                    .uri(path, variables)
                    .header("X-Tenant-Id", tenantId.toString())
                    .retrieve()
                    .body(type);
            return Optional.of(convert.apply(body));
        } catch (HttpClientErrorException.NotFound exception) {
            return Optional.empty();
        } catch (RestClientException | NullPointerException | IllegalArgumentException | ArithmeticException exception) {
            log.warn("{} gave no usable answer: {}", service, exception.toString());
            throw new DependencyUnavailableException(service, exception);
        } finally {
            slots.release();
        }
    }

    private void takeSlot() {
        try {
            if (slots.tryAcquire(slotTimeout.toMillis(), TimeUnit.MILLISECONDS)) {
                return;
            }
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
        }
        log.warn("Too many calls to {} at once", service);
        throw new DependencyUnavailableException(service, null);
    }
}
