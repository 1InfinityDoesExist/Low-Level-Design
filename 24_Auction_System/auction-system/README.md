# Auction System (LLD)

Runnable Spring Boot module for the auction deep-dive. The entity model is small on
purpose: the whole exam is whether `placeBid` is correct under fire. The design centers on
the **atomic bid** (an `AtomicReference<Bid>` CAS retry loop) that kills the lost-update
race, wrapped in a timed close, an immutable bid history, Observer alerts, and proxy
bidding.

## What it demonstrates
- **Atomic bid (CAS loop)**: `Auction.placeBid` reads the current highest, validates, then
  `compareAndSet`s; on failure it **loops and re-validates against the new highest** — so
  two simultaneous bids converge to the true maximum, never a lost update.
- **Immutable history**: `Bid` is a record (a fact, never edited); the append-only log is
  strictly increasing and is the dispute record.
- **State machine**: `AuctionStatus` `CREATED -> ACTIVE -> ENDED_SOLD/ENDED_UNSOLD` (plus
  `CANCELLED`); a bid is legal only while `ACTIVE`, re-checked inside the CAS loop.
- **Timed close (scheduler)**: `AuctionCloser` uses a `ScheduledExecutorService` (an alarm
  on a heap, not a poll) to fire `close()` at `endTime`; a late bid is rejected by the
  **timestamp law** (`now > endTime`).
- **Anti-sniping**: a bid inside the final window pushes `endTime` out (capped) and
  reschedules the close.
- **Reserve + buy-now**: reserve is checked at close (highest < reserve -> UNSOLD); buy-now
  closes through the **same atomic gate** (`compareAndSet(ACTIVE, ENDED_SOLD)`), so a racing
  bid loses.
- **Observer**: `AuctionListener` fires outbid / won / unsold alerts off the bid path.
- **Proxy bidding**: registered proxies auto-counterbid through the **same** `placeBid`
  gate; two proxies (max 500 vs 400) duel to 410 - no second code path, no second race.
- **Money** is `BigDecimal`, compared via `Money.isAtLeast`.

## Run the trace demo (no server, self-terminating)
```
mvn -q -o compile
java -cp auction-system/target/classes com.codivora.education.auction.AuctionDemo
```
Nine drills: basic bidding, validation rejections, the 200-thread race (one winner,
monotonic history), the 120-vs-150 lost-update kill, timed auto-close, reserve UNSOLD,
anti-sniping extension, buy-now, and the proxy duel.

## Notes
Locks are per-auction (here lock-free CAS), never per-service. Notifications are called off
the CAS; a production build queues them (ch.22 broker). Beyond one JVM the CAS becomes a DB
conditional UPDATE.
