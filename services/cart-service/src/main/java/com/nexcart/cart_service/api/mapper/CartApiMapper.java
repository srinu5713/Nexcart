package com.nexcart.cart_service.api.mapper;

import com.nexcart.cart_service.application.result.CartView;
import com.nexcart.cart_service.domain.model.ItemIssue;
import com.nexcart.cart_service.generated.model.Cart;
import com.nexcart.cart_service.generated.model.CartItem;
import com.nexcart.cart_service.generated.model.CartItemIssue;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.ZoneOffset;
import java.util.Currency;

@Component
public class CartApiMapper {

    public Cart cart(CartView view) {
        var source = view.cart();
        int decimals = Currency.getInstance(source.currency()).getDefaultFractionDigits();
        return new Cart(source.id(), source.currency(),
                view.lines().stream().map(line -> item(line, decimals)).toList(),
                money(view.subtotal(), decimals), view.readyForCheckout(),
                source.createdAt().atOffset(ZoneOffset.UTC), source.updatedAt().atOffset(ZoneOffset.UTC));
    }

    private static CartItem item(CartView.Line line, int decimals) {
        CartItem item = new CartItem(line.item().offerId(), line.item().quantity(),
                money(line.item().priceWhenAdded(), decimals),
                line.issues().stream().map(ItemIssue::name).map(CartItemIssue::valueOf).toList())
                .unitPrice(money(line.unitPrice(), decimals))
                .lineTotal(money(line.total(), decimals))
                .availableQuantity(line.availableQuantity());
        if (line.offer() != null) {
            item.sellerId(line.offer().sellerId())
                    .productId(line.offer().productId())
                    .variantId(line.offer().variantId());
        }
        return item;
    }

    /** Offer allows no more decimals than the currency has, so this only adds or drops zeros. */
    private static String money(BigDecimal amount, int decimals) {
        return amount == null ? null : amount.setScale(decimals).toPlainString();
    }
}
