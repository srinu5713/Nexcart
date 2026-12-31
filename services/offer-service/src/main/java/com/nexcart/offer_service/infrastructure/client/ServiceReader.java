package com.nexcart.offer_service.infrastructure.client;

import com.nexcart.offer_service.domain.exception.DependencyUnavailableException;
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

/**
 * Reads the status of a resource in another Nexcart service. Only 404 means "does not exist"; every
 * other failure, including a refused login, means "unknown" and is reported as unavailable.
 */
class ServiceReader {

    private static final Logger log = LoggerFactory.getLogger(ServiceReader.class);

    /** The other services return much more; everything else is ignored on purpose. */
    record Status(String status) {
    }

    private final String service;
    private final RestClient client;

    ServiceReader(String service, String baseUrl, Duration connectTimeout, Duration readTimeout) {
        this.service = service;
        var requests = new JdkClientHttpRequestFactory(
                HttpClient.newBuilder().connectTimeout(connectTimeout).build());
        requests.setReadTimeout(readTimeout);
        this.client = RestClient.builder().baseUrl(baseUrl).requestFactory(requests).build();
    }

    Optional<String> status(UUID tenantId, String path, Object... variables) {
        try {
            Status body = client.get()
                    .uri(path, variables)
                    .header("X-Tenant-Id", tenantId.toString())
                    .retrieve()
                    .body(Status.class);
            if (body == null || body.status() == null) {
                throw new RestClientException("The answer has no status");
            }
            return Optional.of(body.status());
        } catch (HttpClientErrorException.NotFound exception) {
            return Optional.empty();
        } catch (RestClientException exception) {
            log.warn("{} gave no usable answer: {}", service, exception.toString());
            throw new DependencyUnavailableException(service, exception);
        }
    }
}
