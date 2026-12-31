package com.nexcart.cart_service.api.controller;

import com.nexcart.cart_service.api.mapper.CartApiMapper;
import com.nexcart.cart_service.application.service.CartService;
import com.nexcart.cart_service.generated.api.CartsApi;
import com.nexcart.cart_service.generated.model.Cart;
import com.nexcart.cart_service.generated.model.CreateCartRequest;
import com.nexcart.cart_service.generated.model.SetCartItemRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
public class CartsController implements CartsApi {

    private final CartService carts;
    private final CartApiMapper mapper;

    public CartsController(CartService carts, CartApiMapper mapper) {
        this.carts = carts;
        this.mapper = mapper;
    }

    @Override
    public ResponseEntity<Cart> createCart(UUID tenantId, CreateCartRequest request) {
        return ResponseEntity.status(201).body(mapper.cart(carts.create(tenantId, request.getCurrency())));
    }

    @Override
    public ResponseEntity<Cart> getCart(UUID tenantId, UUID cartId) {
        return ResponseEntity.ok(mapper.cart(carts.get(tenantId, cartId)));
    }

    @Override
    public ResponseEntity<Cart> setCartItem(UUID tenantId, UUID cartId, UUID offerId, SetCartItemRequest request) {
        return ResponseEntity.ok(mapper.cart(carts.setItem(tenantId, cartId, offerId, request.getQuantity())));
    }

    @Override
    public ResponseEntity<Void> removeCartItem(UUID tenantId, UUID cartId, UUID offerId) {
        carts.removeItem(tenantId, cartId, offerId);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<Void> deleteCart(UUID tenantId, UUID cartId) {
        carts.delete(tenantId, cartId);
        return ResponseEntity.noContent().build();
    }
}
