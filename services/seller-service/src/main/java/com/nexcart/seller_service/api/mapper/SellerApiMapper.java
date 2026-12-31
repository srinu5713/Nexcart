package com.nexcart.seller_service.api.mapper;

import com.nexcart.seller_service.domain.repository.PageResult;
import com.nexcart.seller_service.generated.model.Seller;
import com.nexcart.seller_service.generated.model.SellerPage;
import com.nexcart.seller_service.generated.model.SellerStatus;
import com.nexcart.seller_service.generated.model.SellerStatusChange;
import com.nexcart.seller_service.generated.model.SellerStatusHistory;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Translates between the domain and the generated contract models, including ETag and If-Match. */
@Component
public class SellerApiMapper {

    private static final Pattern ETAG = Pattern.compile("\"([0-9]{1,18})\"");

    public ResponseEntity<Seller> respond(int status, com.nexcart.seller_service.domain.model.Seller seller) {
        return ResponseEntity.status(status)
                .eTag("\"" + seller.version() + "\"")
                .body(seller(seller));
    }

    public long version(String ifMatch) {
        Matcher matcher = ETAG.matcher(ifMatch.trim());
        if (!matcher.matches()) {
            throw new IllegalArgumentException("If-Match must be the ETag of the seller, including its quotes");
        }
        return Long.parseLong(matcher.group(1));
    }

    public SellerPage page(PageResult<com.nexcart.seller_service.domain.model.Seller> source) {
        return new SellerPage(source.items().stream().map(this::seller).toList(),
                source.page(), source.size(), source.totalElements());
    }

    public SellerStatusHistory history(List<com.nexcart.seller_service.domain.model.SellerStatusChange> source) {
        return new SellerStatusHistory(source.stream()
                .map(change -> new SellerStatusChange(status(change.toStatus()), time(change.changedAt()))
                        .fromStatus(status(change.fromStatus()))
                        .reason(change.reason()))
                .toList());
    }

    public com.nexcart.seller_service.domain.model.SellerStatus status(SellerStatus source) {
        return source == null ? null : com.nexcart.seller_service.domain.model.SellerStatus.valueOf(source.name());
    }

    private static SellerStatus status(com.nexcart.seller_service.domain.model.SellerStatus source) {
        return source == null ? null : SellerStatus.valueOf(source.name());
    }

    private Seller seller(com.nexcart.seller_service.domain.model.Seller source) {
        return new Seller(source.id(), source.code(), source.displayName(), status(source.status()),
                source.version(), time(source.createdAt()), time(source.updatedAt()))
                .legalName(source.legalName())
                .countryCode(source.countryCode())
                .contactEmail(source.contactEmail())
                .contactPhone(source.contactPhone());
    }

    private static OffsetDateTime time(Instant instant) {
        return instant.atOffset(ZoneOffset.UTC);
    }
}
