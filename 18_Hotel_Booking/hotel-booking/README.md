# Hotel Booking (LLD)

Runnable Spring Boot module for the Hotel Booking design deep-dive. The crux is
**availability by date-range overlap** on half-open intervals `[checkIn, checkOut)`,
the **per-type inventory count** model, and the **last-room concurrency race** solved by
an atomic, all-or-nothing per-night claim.

## What it demonstrates
- **Half-open `DateRange`**: `nights = checkOut - checkIn`, overlap iff
  `a1 < b2 && b1 < a2` — same-day turnover (checkout day = next check-in day) never clashes.
- **Per-type availability (Model A)**: `AvailabilityStore` tracks `sold` per
  `(roomType, night)`. `InMemoryAvailabilityStore.reserveRange` does a CAS conditional
  increment per night guarded by `sold < capacity`, and **rolls back** every night if any
  night is sold out (all-or-nothing across the stay).
- **Overbooking as a policy knob**: capacity = `totalUnits + overbookMargin`, the guard
  relaxed, never dropped.
- **State machine**: `Booking` moves `HELD -> CONFIRMED -> CHECKED_IN -> CHECKED_OUT`, with
  `CANCELLED` from HELD/CONFIRMED; a HELD hold past its TTL is released
  (`releaseExpiredHolds`).
- **Strategy x2**: `PricingStrategy` (`SeasonalWeekendPricing` sums per-night rates,
  weekend x1.2; `FlatNightlyPricing`) and `CancellationPolicy` (`FreeCancellationWindow`,
  `NonRefundablePolicy`).
- **Observer**: `ConfirmationNotifier` reacts to CONFIRMED. **Idempotency**: a booking key
  makes a double-tap book once. **Money** as `BigDecimal` (scale 2, HALF_EVEN).

## Run the trace demo (no server, self-terminating)
```
mvn -q -o compile
java -cp target/classes com.codivora.education.hotel.HotelDemo
```

## Run the REST service
```
mvn -q spring-boot:run
./curl.sh
```
Endpoints: `GET /hotel/availability`, `POST /hotel/bookings`,
`POST /hotel/bookings/{id}/confirm`, `POST /hotel/bookings/{id}/cancel`,
`GET /hotel/bookings/{id}`. Seeded room types: `deluxe` (3 units, margin 1, INR 5000),
`suite` (2 units, INR 9000).
