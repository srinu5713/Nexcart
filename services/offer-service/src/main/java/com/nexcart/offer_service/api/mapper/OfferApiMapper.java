package com.nexcart.offer_service.api.mapper;

import com.nexcart.offer_service.domain.repository.PageResult;
import com.nexcart.offer_service.generated.model.Offer;
import com.nexcart.offer_service.generated.model.OfferCondition;
import com.nexcart.offer_service.generated.model.OfferPage;
import com.nexcart.offer_service.generated.model.OfferStatus;
import com.nexcart.offer_service.generated.model.Price;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Translates between the domain and the generated contract models, including ETag and If-Match. */
@Component
public class OfferApiMapper {

    private static final Pattern ETAG = Pattern.compile("\"([0-9]{1,18})\"");

    public ResponseEntity<Offer> respond(int status, com.nexcart.offer_service.domain.model.Offer offer) {
        return ResponseEntity.status(status)
                .eTag("\"" + offer.version() + "\"")
                .body(offer(offer));
    }

    public long version(String ifMatch) {
        Matcher matcher = ETAG.matcher(ifMatch.trim());
        if (!matcher.matches()) {
            throw new IllegalArgumentException("If-Match must be the ETag of the offer, including its quotes");
        }
        return Long.parseLong(matcher.group(1));
    }

    public OfferPage page(PageResult<com.nexcart.offer_service.domain.model.Offer> source) {
        return new OfferPage(source.items().stream().map(this::offer).toList(),
                source.page(), source.size(), source.totalElements());
    }

    public com.nexcart.offer_service.domain.model.Price price(Price source) {
        return source == null ? null
                : new com.nexcart.offer_service.domain.model.Price(new BigDecimal(source.getAmount()), source.getCurrency());
    }

    public com.nexcart.offer_service.domain.model.OfferStatus status(OfferStatus source) {
        return source == null ? null : com.nexcart.offer_service.domain.model.OfferStatus.valueOf(source.name());
    }

    public com.nexcart.offer_service.domain.model.OfferCondition condition(OfferCondition source) {
        return com.nexcart.offer_service.domain.model.OfferCondition.valueOf(source.name());
    }

    private Offer offer(com.nexcart.offer_service.domain.model.Offer source) {
        return new Offer(source.id(), source.sellerId(), source.productId(), source.variantId(),
                OfferCondition.valueOf(source.condition().name()),
                new Price(source.price().amount().toPlainString(), source.price().currency()),
                OfferStatus.valueOf(source.status().name()),
                source.version(), time(source.createdAt()), time(source.updatedAt()))
                .sellerSku(source.sellerSku());
    }

    private static OffsetDateTime time(Instant instant) {
        return instant.atOffset(ZoneOffset.UTC);
    }
}
