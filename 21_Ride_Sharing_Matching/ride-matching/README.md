# Ride-Sharing Matching (LLD)

Runnable Spring Boot module for the ride-matching deep-dive. It models the single-process
core of Uber-style dispatch: a spatial index for fast nearest lookup, a driver state
machine, an atomic offer-accept claim, and pluggable matching / pricing strategies.

## What it demonstrates
- **Spatial index (grid)**: `GeoIndex` / `GridGeoIndex` bucket drivers into cells
  (`cellId = f(lat,lng)`); `nearby()` scans the rider's cell + 8 neighbours (a 3x3 block)
  and **ring-expands** outward when empty. Nearest lookup is O(candidates), not O(all).
- **Driver state machine**: `Driver` holds an `AtomicReference<DriverState>`
  (`OFFLINE -> AVAILABLE -> OFFERED -> EN_ROUTE -> ON_TRIP -> AVAILABLE`); only AVAILABLE
  drivers are matchable and every transition is guarded.
- **Atomic claim (concurrency)**: `Driver.claim()` is a `compareAndSet(AVAILABLE, OFFERED)`
  so two riders offered the same driver cannot double-book — exactly one wins, the loser
  re-matches.
- **Offer protocol**: `SequentialDispatch` offers down the ranked list; a driver may
  `ACCEPTED` / `DECLINED` / `TIMED_OUT` and the loop falls through to the next candidate.
- **Strategy x3**: `MatchingStrategy` (`NearestDriverStrategy`, `HighestRatedStrategy`),
  `DispatchStrategy` (`SequentialDispatch`), `PricingStrategy` (`LinearSurgePricing`).
- **Trip lifecycle state machine**: `REQUESTED -> ASSIGNED -> ONGOING -> COMPLETED/CANCELLED`.
- **Surge pricing (BigDecimal)**: `fare = (base + perKm*dist + perMin*time) x surge`, with
  `SurgeCalculator` mapping demand/supply to a capped multiplier.
- **Observer**: `TripObserver` / `ConsoleTripObserver` fan trip events out to rider and
  driver apps.
- **Location stream**: `GeoIndex.move()` re-buckets a driver only when the cell changes.

## Run the trace demo (no server, self-terminating)
```
mvn -q -o compile
java -cp ride-matching/target/classes com.codivora.education.ridesharing.RideMatchingDemo
```
The demo walks all nine drills: grid lookup, trip lifecycle, offer/decline, ring
expansion, no-driver failure, the atomic-claim race, surge pricing, re-bucketing, and a
strategy swap.

## Edge cases covered
No drivers in the 3x3 block (ring expansion), no drivers within the rings (graceful
failure), two riders one driver (atomic claim), driver declines / times out (fall to next).
