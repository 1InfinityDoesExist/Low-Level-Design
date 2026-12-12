# Movie Booking (BookMyShow LLD)

Models the seat lifecycle `AVAILABLE -> HELD (with TTL) -> BOOKED` and guarantees the core
invariant: **no two users ever book the same seat**. The claim is an atomic conditional
check-and-set (the in-memory analogue of `UPDATE show_seat SET status='HELD' WHERE
status='AVAILABLE'`), so the read and the write never split apart.

## What it demonstrates
- **Key entity `ShowSeat`** (per seat per show) carrying status, `heldBy`, `holdExpiresAt`,
  `version` — not the physical `Seat`.
- **State pattern**: guarded transitions on `ShowSeat` (`tryHold`/`tryConfirm`/`releaseIfExpired`)
  and `Booking` (PENDING -> CONFIRMED | EXPIRED | CANCELLED).
- **Concurrency**: `synchronized` compare-and-set closes the check-then-act gap; the demo runs
  two threads at one seat and exactly one wins.
- **Multi-seat cart**: claimed in sorted seat order (no deadlock), all-or-nothing rollback.
- **TTL hold + lazy expiry + sweeper**: abandoned holds return to the pool; confirm re-checks
  expiry so an expired hold is never charged.
- **Idempotency**: a client idempotency key makes a retried hold return the first booking.
- **Strategy**: `PricingStrategy` (base / weekend surge), `PaymentStrategy` (card / UPI / wallet).
- **Factory**: `PaymentFactory.create(mode)`. **Observer**: seat-map push + notification on
  confirm. **Singleton**: one `SeatLockManager`. **Repository**: `ShowRepository`,
  `BookingRepository`. **DIP**: `SeatLock` interface hides DB-row vs Redis.

## Run the trace demo (no server)
```bash
mvn -q -o compile
java -cp target/classes com.codivora.education.booking.demo.BookingDemo
```

## Run the REST service
```bash
mvn spring-boot:run
# then, in another shell:
./curl.sh
```
