package com.nexcart.seller_service.api.controller;

import com.nexcart.seller_service.api.mapper.SellerApiMapper;
import com.nexcart.seller_service.application.command.ChangeSellerStatusCommand;
import com.nexcart.seller_service.application.service.SellerService;
import com.nexcart.seller_service.domain.model.SellerAction;
import com.nexcart.seller_service.generated.api.SellerAdministrationApi;
import com.nexcart.seller_service.generated.model.Seller;
import com.nexcart.seller_service.generated.model.StatusReasonRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * Marketplace staff decisions. Kept apart from the seller's own operations so that one role rule can
 * protect the whole controller once JWT authorization exists; until then nothing stops self-approval.
 */
@RestController
public class SellerAdministrationController implements SellerAdministrationApi {

    private final SellerService sellers;
    private final SellerApiMapper mapper;

    public SellerAdministrationController(SellerService sellers, SellerApiMapper mapper) {
        this.sellers = sellers;
        this.mapper = mapper;
    }

    @Override
    public ResponseEntity<Seller> approveSeller(UUID tenantId, UUID sellerId, String ifMatch) {
        return change(tenantId, sellerId, ifMatch, SellerAction.APPROVE, null);
    }

    @Override
    public ResponseEntity<Seller> rejectSeller(
            UUID tenantId, UUID sellerId, String ifMatch, StatusReasonRequest request) {
        return change(tenantId, sellerId, ifMatch, SellerAction.REJECT, request.getReason());
    }

    @Override
    public ResponseEntity<Seller> suspendSeller(
            UUID tenantId, UUID sellerId, String ifMatch, StatusReasonRequest request) {
        return change(tenantId, sellerId, ifMatch, SellerAction.SUSPEND, request.getReason());
    }

    @Override
    public ResponseEntity<Seller> reinstateSeller(UUID tenantId, UUID sellerId, String ifMatch) {
        return change(tenantId, sellerId, ifMatch, SellerAction.REINSTATE, null);
    }

    @Override
    public ResponseEntity<Seller> closeSeller(
            UUID tenantId, UUID sellerId, String ifMatch, StatusReasonRequest request) {
        return change(tenantId, sellerId, ifMatch, SellerAction.CLOSE, request.getReason());
    }

    private ResponseEntity<Seller> change(
            UUID tenantId, UUID sellerId, String ifMatch, SellerAction action, String reason) {
        return mapper.respond(200, sellers.changeStatus(new ChangeSellerStatusCommand(
                tenantId, sellerId, mapper.version(ifMatch), action, reason)));
    }
}
