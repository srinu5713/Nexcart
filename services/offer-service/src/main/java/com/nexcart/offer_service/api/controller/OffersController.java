package com.nexcart.offer_service.api.controller;

import com.nexcart.offer_service.api.mapper.OfferApiMapper;
import com.nexcart.offer_service.application.command.CreateOfferCommand;
import com.nexcart.offer_service.application.command.UpdateOfferCommand;
import com.nexcart.offer_service.application.service.OfferService;
import com.nexcart.offer_service.domain.model.OfferAction;
import com.nexcart.offer_service.generated.api.OffersApi;
import com.nexcart.offer_service.generated.model.CreateOfferRequest;
import com.nexcart.offer_service.generated.model.Offer;
import com.nexcart.offer_service.generated.model.OfferPage;
import com.nexcart.offer_service.generated.model.OfferStatus;
import com.nexcart.offer_service.generated.model.UpdateOfferRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
public class OffersController implements OffersApi {

    private final OfferService offers;
    private final OfferApiMapper mapper;

    public OffersController(OfferService offers, OfferApiMapper mapper) {
        this.offers = offers;
        this.mapper = mapper;
    }

    @Override
    public ResponseEntity<Offer> createOffer(UUID tenantId, CreateOfferRequest request) {
        return mapper.respond(201, offers.create(new CreateOfferCommand(
                tenantId, request.getSellerId(), request.getProductId(), request.getVariantId(),
                mapper.condition(request.getCondition()), mapper.price(request.getPrice()),
                request.getSellerSku())));
    }

    @Override
    public ResponseEntity<Offer> getOffer(UUID tenantId, UUID offerId) {
        return mapper.respond(200, offers.get(tenantId, offerId));
    }

    @Override
    public ResponseEntity<OfferPage> listOffers(
            UUID tenantId, UUID sellerId, UUID variantId, OfferStatus status, Integer page, Integer size) {
        return ResponseEntity.ok(mapper.page(
                offers.list(tenantId, sellerId, variantId, mapper.status(status), page, size)));
    }

    @Override
    public ResponseEntity<Offer> updateOffer(
            UUID tenantId, UUID offerId, String ifMatch, UpdateOfferRequest request) {
        return mapper.respond(200, offers.update(new UpdateOfferCommand(
                tenantId, offerId, mapper.version(ifMatch),
                mapper.price(request.getPrice()), request.getSellerSku())));
    }

    @Override
    public ResponseEntity<Offer> publishOffer(UUID tenantId, UUID offerId, String ifMatch) {
        return perform(tenantId, offerId, ifMatch, OfferAction.PUBLISH);
    }

    @Override
    public ResponseEntity<Offer> pauseOffer(UUID tenantId, UUID offerId, String ifMatch) {
        return perform(tenantId, offerId, ifMatch, OfferAction.PAUSE);
    }

    @Override
    public ResponseEntity<Offer> archiveOffer(UUID tenantId, UUID offerId, String ifMatch) {
        return perform(tenantId, offerId, ifMatch, OfferAction.ARCHIVE);
    }

    private ResponseEntity<Offer> perform(UUID tenantId, UUID offerId, String ifMatch, OfferAction action) {
        return mapper.respond(200, offers.perform(tenantId, offerId, mapper.version(ifMatch), action));
    }
}
