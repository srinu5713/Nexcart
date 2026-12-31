package com.nexcart.order_service.api.controller;

import com.nexcart.order_service.api.mapper.OrderApiMapper;
import com.nexcart.order_service.application.service.OrderService;
import com.nexcart.order_service.domain.model.CancelReason;
import com.nexcart.order_service.generated.api.OrdersApi;
import com.nexcart.order_service.generated.model.ConfirmOrderRequest;
import com.nexcart.order_service.generated.model.Order;
import com.nexcart.order_service.generated.model.PlaceOrderRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.UUID;

@RestController
public class OrdersController implements OrdersApi {

    private final OrderService orders;
    private final OrderApiMapper mapper;

    public OrdersController(OrderService orders, OrderApiMapper mapper) {
        this.orders = orders;
        this.mapper = mapper;
    }

    @Override
    public ResponseEntity<Order> placeOrder(UUID tenantId, PlaceOrderRequest request) {
        var placement = orders.place(
                tenantId, request.getCartId(), new BigDecimal(request.getExpectedItemsTotal()));
        return ResponseEntity.status(placement.created() ? 201 : 200).body(mapper.order(placement.order()));
    }

    @Override
    public ResponseEntity<Order> getOrder(UUID tenantId, UUID orderId) {
        return ResponseEntity.ok(mapper.order(orders.get(tenantId, orderId)));
    }

    @Override
    public ResponseEntity<Order> cancelOrder(UUID tenantId, UUID orderId) {
        return ResponseEntity.ok(mapper.order(orders.cancel(tenantId, orderId, CancelReason.REQUESTED)));
    }

    @Override
    public ResponseEntity<Order> confirmOrder(UUID tenantId, UUID orderId, ConfirmOrderRequest request) {
        return ResponseEntity.ok(mapper.order(
                orders.confirm(tenantId, orderId, request.getPaymentReference())));
    }
}
