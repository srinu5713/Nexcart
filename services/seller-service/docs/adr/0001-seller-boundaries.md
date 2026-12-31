# ADR-0001 Seller ownership and boundaries
Status: Proposed

- Seller owns the seller record, its lifecycle and the history of status changes. It does not know about offers, products, stock or payouts.
- Other services store only the seller ID. They must treat a seller as able to trade only while it is `ACTIVE`.
- How they learn about a suspension (asking Seller, or an event) is decided with the Offer service, which is the first to need it.
- Changes use `If-Match` instead of a lock: edits to one seller rarely collide, and a reviewer must not approve details that changed after they were read.
- Tax numbers, bank details and identity documents are left out until there is authentication, access control and a decision on how to protect them.
