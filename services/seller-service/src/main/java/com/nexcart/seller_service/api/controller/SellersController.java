package com.nexcart.seller_service.api.controller;

import com.nexcart.seller_service.api.mapper.SellerApiMapper;
import com.nexcart.seller_service.application.command.ChangeSellerStatusCommand;
import com.nexcart.seller_service.application.command.CreateSellerCommand;
import com.nexcart.seller_service.application.command.UpdateSellerCommand;
import com.nexcart.seller_service.application.service.SellerService;
import com.nexcart.seller_service.domain.model.SellerAction;
import com.nexcart.seller_service.generated.api.SellersApi;
import com.nexcart.seller_service.generated.model.CreateSellerRequest;
import com.nexcart.seller_service.generated.model.Seller;
import com.nexcart.seller_service.generated.model.SellerPage;
import com.nexcart.seller_service.generated.model.SellerStatus;
import com.nexcart.seller_service.generated.model.SellerStatusHistory;
import com.nexcart.seller_service.generated.model.UpdateSellerRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/** What a seller does with its own record. */
@RestController
public class SellersController implements SellersApi {

    private final SellerService sellers;
    private final SellerApiMapper mapper;

    public SellersController(SellerService sellers, SellerApiMapper mapper) {
        this.sellers = sellers;
        this.mapper = mapper;
    }

    @Override
    public ResponseEntity<Seller> createSeller(UUID tenantId, CreateSellerRequest request) {
        return mapper.respond(201, sellers.create(new CreateSellerCommand(
                tenantId, request.getCode(), request.getDisplayName(), request.getLegalName(),
                request.getCountryCode(), request.getContactEmail(), request.getContactPhone())));
    }

    @Override
    public ResponseEntity<Seller> getSeller(UUID tenantId, UUID sellerId) {
        return mapper.respond(200, sellers.get(tenantId, sellerId));
    }

    @Override
    public ResponseEntity<SellerPage> listSellers(UUID tenantId, SellerStatus status, Integer page, Integer size) {
        return ResponseEntity.ok(mapper.page(sellers.list(tenantId, mapper.status(status), page, size)));
    }

    @Override
    public ResponseEntity<Seller> updateSeller(
            UUID tenantId, UUID sellerId, String ifMatch, UpdateSellerRequest request) {
        return mapper.respond(200, sellers.update(new UpdateSellerCommand(
                tenantId, sellerId, mapper.version(ifMatch), request.getDisplayName(), request.getLegalName(),
                request.getCountryCode(), request.getContactEmail(), request.getContactPhone())));
    }

    @Override
    public ResponseEntity<Seller> submitSeller(UUID tenantId, UUID sellerId, String ifMatch) {
        return mapper.respond(200, sellers.changeStatus(new ChangeSellerStatusCommand(
                tenantId, sellerId, mapper.version(ifMatch), SellerAction.SUBMIT, null)));
    }

    @Override
    public ResponseEntity<SellerStatusHistory> getSellerStatusHistory(UUID tenantId, UUID sellerId) {
        return ResponseEntity.ok(mapper.history(sellers.statusHistory(tenantId, sellerId)));
    }
}
