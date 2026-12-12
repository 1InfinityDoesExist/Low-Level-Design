# Food Delivery (LLD)

Runnable Spring Boot module for the food-delivery deep-dive. The centerpiece is the
**order state machine** (legal transitions as data, enforced in one place with an atomic
CAS), plus a pluggable partner-assignment Strategy and the accept/cancel concurrency race.

## What it demonstrates
- **Order state machine**: `OrderState` holds the legal-transitions map;
  `Order.transitionTo(next, actor)` checks legality then `compareAndSet`s — illegal jumps
  return `false`, and two racing transitions have exactly one winner. Every successful move
  appends a `TransitionRecord` (audit log).
- **Three actors, one lifecycle owner**: customer / restaurant / delivery-agent all mutate
  one `Order` through `DeliveryService`; `PLACED -> CONFIRMED -> PREPARING -> READY ->
  PICKED_UP -> OUT_FOR_DELIVERY -> DELIVERED`, with `CANCELLED` / `REJECTED` as escapes.
- **Assignment Strategy + geo-index**: `AssignmentService` composes a `GridGeoIndex`
  (nearby lookup) with an `AssignmentStrategy` (`NearestFirstStrategy`,
  `RatingWeightedStrategy`, `HybridStrategy`); the chosen agent is claimed with an atomic
  `compareAndSet(AVAILABLE, BUSY)` so two orders never double-book one agent.
- **Snapshot pricing (BigDecimal)**: the cart freezes item prices into `OrderLine`s;
  `CompositePricing` composes items + distance fee x surge + tax into a `Bill`.
- **Availability flag**: `MenuItem.available` is an `AtomicBoolean`; `placeOrder`
  revalidates and fails with the exact unavailable items.
- **Observer**: `OrderObserver` fans transition events to customer / restaurant views.

## Run the trace demo (no server, self-terminating)
```
mvn -q -o compile
java -cp food-delivery/target/classes com.codivora.education.fooddelivery.FoodDeliveryDemo
```
Ten drills: happy path, illegal-jump rejection, the accept/cancel-family race, item
unavailable, restaurant closed, no agent, strategy swap, the two-orders-one-agent race,
cancel-after-pickup, and the transition audit log.

## Run the REST service
```
mvn -q -o spring-boot:run
./curl.sh
```
Seeded with restaurant `r1` and agents `a1/a2/a3`. Endpoints: `POST /orders`,
`POST /orders/{id}/{accept|prepare|assign|ready|pickup|out-for-delivery|deliver|cancel}`,
`GET /orders/{id}`, `POST /restaurants/{rid}/items/{iid}/availability`. Illegal transitions
return 409, unavailable items 409, missing orders 404.
