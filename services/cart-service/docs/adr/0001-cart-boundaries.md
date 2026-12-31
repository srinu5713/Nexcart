# ADR-0001 What a cart stores and when it asks others
Status: Accepted

- A cart stores offer IDs, quantities and the price the shopper last accepted. Everything else belongs to other services and is read each time the cart is shown, because offers, sellers, variants and stock can change at any time.
- Showing a cart never fails because a neighbour is down. The affected items are `UNVERIFIED` and the cart is not ready for checkout. Adding an item does need Offer, because there is no price to record without it.
- A cart reserves no stock. Otherwise abandoned carts would hold stock that others want to buy. Order reserves it at checkout.
- Order must check everything again. `readyForCheckout` describes one moment, not a promise.
- `PUT` sets the total quantity, so a repeated request cannot add twice and no idempotency key is needed.
- One currency per cart, at most 30 different items, at most 99 of each. The item limit also limits the calls to other services: up to 5 per item. Cart also sends each service at most 64 calls at a time. If that becomes too little, the next step is an operation that reads many offers in one call.
- Plain SQL (`JdbcClient`) instead of JPA, because the writes are single upserts and deletes.
- Not chosen: copying offers and prices into Cart through events. It would save calls, but it needs a message broker and shows old prices while events are delayed. Revisit when measurements show that reading a cart is too slow.
