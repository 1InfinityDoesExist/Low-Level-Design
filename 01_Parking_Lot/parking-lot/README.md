# Parking Lot (LLD)

Runnable Spring Boot module for the Parking Lot design deep-dive. It models the full
domain and demonstrates every pattern and edge case the chapter teaches.

## What it demonstrates
- **Entities**: `ParkingLot` (Facade), `ParkingFloor`, `ParkingSpot` (+ `EvSpot` where
  behaviour differs), `Vehicle` (`Bike`/`Car`/`Truck`), `Ticket`, `Receipt`, `Payment`
  (`Cash`/`Card`), `EntrancePanel`/`ExitPanel`, `ParkingSpotManager`.
- **Strategy x2**: `SpotAssignmentStrategy` (`NearestFirstAssignment`,
  `EvSpotAwareAssignment`) and `PricingStrategy` (`HourlyPricing`, `SlabbedPricing`,
  `WeekendSurchargePricing` decorator, `LostTicketPricing`).
- **Factory**: `VehicleFactory`. **Singleton**: one injected `ParkingLot` bean (DI over
  GoF static). **Observer**: `DisplayBoard`/`AuditLog` react to spot events. **State**:
  `SpotState` machine `FREE -> RESERVED -> OCCUPIED -> OUT_OF_SERVICE`.
- **Concurrency corner**: per-type `PriorityBlockingQueue` (nearest-first, atomic poll)
  plus `AtomicReference` CAS on `ParkingSpot.assign` — the "two cars, one spot" race and
  its fix.
- **Money** as integer minor units (never `double`), **idempotent unpark**, grace period,
  clock-skew guard, tight-fit-first allocation, precise per-type lot-full failure.

## Run the trace demo (no server, self-terminating)
```
mvn -q -o compile
java -cp target/classes com.codivora.education.parkinglot.ParkingLotDemo
```

## Run the REST service
```
mvn -q spring-boot:run
./curl.sh
```
Endpoints: `POST /parking/park`, `POST /parking/unpark/{ticketId}`, `GET /parking/status`.
