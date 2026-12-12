# Online Shopping Cart (LLD)

Runnable Spring Boot module for the Shopping Cart design deep-dive. The cart holds
**facts** (line items with snapshot prices), the pricing pipeline holds **opinions**
(ordered, stackable rules with tax always last), and checkout owns **integrity**
(revalidate prices -> atomic stock claim -> idempotent order).

## What it demonstrates
- **Entities**: `Cart` (mutable, no stored total) / `CartItem` (snapshots
  `unitPriceAtAdd` — Memento-flavored) / `Product` (read-only catalog) / `Order` +
  `OrderLine` (immutable, frozen at checkout).
- **Strategy pipeline (centerpiece)**: `PricingRule` (`PercentOff`, `FlatOff`,
  `BuyXGetY`, `SpendAndSave`) walked in **declared order** by `PricingPipeline`;
  `ShippingStrategy` (free-over-threshold on the *discounted* base) then
  `TaxStrategy` (`RegionTax`, always terminal). Exclusivity groups resolve **best-of**.
- **Factory**: `PricingRuleFactory` hydrates rules from `RuleConfig` rows — marketing
  ships promos as data, engine stays closed (OCP).
- **Facade**: `CheckoutService` = revalidate -> claim -> freeze -> order.
- **Concurrency corner**: oversell fixed by an atomic conditional decrement
  (`InMemoryInventoryService` CAS loop); double-checkout fixed by an **idempotency key**
  (`computeIfAbsent` — same key returns the same `Order`).
- **Drills**: stacking-order changes the total by INR 40, clamp-at-zero, price-drift
  surfaced (`PriceChangedException`), guest-cart merge (union + summed/capped qty,
  idempotent via `MERGED` flag), empty-cart rejection.
- **Money** as `BigDecimal` (scale 2, HALF_EVEN) via the `Money` value object.

## Run the trace demo (no server, self-terminating)
```
mvn -q -o compile
java -cp target/classes com.codivora.education.cart.CartDemo
```

## Run the REST service
```
mvn -q spring-boot:run
./curl.sh
```
Endpoints: `POST /carts`, `POST /carts/{id}/items`, `PUT /carts/{id}/items/{productId}`,
`DELETE /carts/{id}/items/{productId}`, `POST /carts/{id}/coupons`,
`POST /carts/{id}/checkout`, `GET /carts/{id}`.

Seeded products: `p-shirt` (INR 400), `p-jeans` (INR 1200), `p-mug` (INR 250),
`p-phone` (INR 9999, stock 3). Coupons: `SAVE10`. Auto promos: `B2G1_SHIRT`, `SPEND2000`.
