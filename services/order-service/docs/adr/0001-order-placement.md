# ADR-0001 How an order keeps several services consistent
Status: Accepted

Placing an order changes data in Order and Inventory. No single database transaction covers both, so any step can fail after an earlier one succeeded.

- **Order drives the steps itself (a saga with a coordinator).** Each step is saved in Order's database first and can be repeated safely. Not chosen: events between services. They need a message broker, and the state of one order would be spread over several services.
- **Reservations run out by themselves.** They last 10 minutes longer than the time to pay. If releasing stock fails, nothing is lost for good; the stock is only blocked a little longer.
- **A reservation is written down before Inventory is asked.** If the answer is lost, the retry repeats the same request with the same key. Otherwise the retry would see its own reservation as stock sold to someone else.
- **A cart has at most one order that is not cancelled**, enforced by a unique index. The cart ID therefore does the work of an idempotency key: a double click or a repeated request returns the same order.
- **The shopper agrees to a total.** The request carries the total that was shown, and a different one is refused.
- **Order asks Cart for the check of offers, sellers, variants, prices and stock.** Cart does it anew for each request. Repeating those rules here would let the two drift apart. Only the reservation itself guarantees the stock.
- **A payment is saved before the stock is taken.** If Inventory does not answer, the order stays `CONFIRMING` and a background job finishes it.
- **`REVIEW_REQUIRED` is for people.** It means paid, but a reservation was lost, for example because Inventory was unreachable for more than 10 minutes. Refunding automatically has to wait for the Payment service.
- One line can use stock from several locations, because Cart shows the sum of all locations.
- Not included yet: address, shipping cost, tax, discounts, product names, a list of orders, and splitting an order by seller. Listing needs a login first, because it would show the orders of all shoppers.
