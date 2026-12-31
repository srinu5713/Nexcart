package com.nexcart.order_service.api.mapper;

import com.nexcart.order_service.generated.model.CancelReason;
import com.nexcart.order_service.generated.model.Order;
import com.nexcart.order_service.generated.model.OrderItem;
import com.nexcart.order_service.generated.model.OrderStatus;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.ZoneOffset;
import java.util.Currency;

@Component
public class OrderApiMapper {

    public Order order(com.nexcart.order_service.domain.model.Order source) {
        int decimals = Currency.getInstance(source.currency()).getDefaultFractionDigits();
        Order order = new Order(source.id(), source.cartId(), OrderStatus.valueOf(source.status().name()),
                source.currency(),
                source.lines().stream()
                        .map(line -> new OrderItem(line.offerId(), line.sellerId(), line.productId(),
                                line.variantId(), line.quantity(), money(line.unitPrice(), decimals),
                                money(line.total(), decimals)))
                        .toList(),
                money(source.itemsTotal(), decimals), source.payUntil().atOffset(ZoneOffset.UTC),
                source.createdAt().atOffset(ZoneOffset.UTC), source.updatedAt().atOffset(ZoneOffset.UTC));
        if (source.cancelReason() != null) {
            order.cancelReason(CancelReason.valueOf(source.cancelReason().name()));
        }
        return order.paymentReference(source.paymentReference());
    }

    /** Offer allows no more decimals than the currency has, so this only drops zeros. */
    private static String money(BigDecimal amount, int decimals) {
        return amount.setScale(decimals).toPlainString();
    }
}
