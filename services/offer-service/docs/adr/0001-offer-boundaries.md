# ADR-0001 Offer ownership and its dependencies
Status: Accepted

- Offer owns the link between a seller and a Catalog variant, its condition, the seller's price and the listing status. It stores only IDs of sellers, products and variants.
- Pricing keeps the marketplace's own price lists. The price a seller asks lives here.
- Offer asks Seller and Catalog over HTTP when an offer is created or published. We chose this over events because it needs no message broker, and nothing else needs one yet.
- No answer means no. An offer is never published on a guess.
- The calls run outside database transactions, so a slow neighbour cannot use up Offer's connections. The version check on save catches changes made meanwhile.
- Accepted gap: a later suspension does not unpublish offers. Cart and Order must check the seller again. Revisit with events when a second service needs to react to seller changes.
