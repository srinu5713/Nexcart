package com.nexcart.cart_service.application.result;

import com.nexcart.cart_service.application.port.Marketplace.OfferDetails;
import com.nexcart.cart_service.domain.model.Cart;
import com.nexcart.cart_service.domain.model.CartItem;
import com.nexcart.cart_service.domain.model.ItemIssue;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

/** A cart as it stands right now. */
public record CartView(Cart cart, List<Line> lines) {

    /**
     * offer is null when unknown. unitPrice is null when unknown or not for sale. availableQuantity is
     * set only when stock is short, so the exact stock of a seller stays private.
     */
    public record Line(
            CartItem item, OfferDetails offer, BigDecimal unitPrice, Integer availableQuantity,
            List<ItemIssue> issues) {

        public BigDecimal total() {
            return unitPrice == null ? null : unitPrice.multiply(BigDecimal.valueOf(item.quantity()));
        }
    }

    public BigDecimal subtotal() {
        return lines.stream().map(Line::total).filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public boolean readyForCheckout() {
        return !lines.isEmpty() && lines.stream().allMatch(line -> line.issues().isEmpty());
    }
}
