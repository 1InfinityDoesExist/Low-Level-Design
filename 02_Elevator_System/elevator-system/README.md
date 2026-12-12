# Elevator System

A runnable low-level design of a multi-car elevator group controller.

## Design

- **State pattern** — `ElevatorState` (`IDLE`, `MOVING_UP`, `MOVING_DOWN`, `DOORS_OPEN`) drives each
  car; `next(car)` encodes the LOOK algorithm (keep serving stops in the current direction, reverse
  only when none remain ahead).
- **Strategy pattern** — `SchedulingStrategy` picks which car answers a hall call:
  - `NearestCarStrategy` — distance cost with a wrong-way penalty and starvation aging.
  - `SectoringStrategy` — each car owns a floor zone.
- **Observer pattern** — `CarObserver` / `Display` records floor and door events.
- Domain: `ElevatorSystem` (facade) → `ElevatorController` (dispatch + tick) → `ElevatorCar`
  (LOOK stop set, `Door`, invariants). `Request` → `HallCall` / `CarCall`.

## Run

```
mvn -q -o compile
java -cp target/classes com.codivora.education.elevator.ElevatorDemo
```

## What the demo shows

- **A** — one car sweeps down to serve `5, 3`, then reverses up for `8, 9` (LOOK), with the observer log.
- **B** — nearest-car dispatch picks the closer car per hall call.
- **C** — sectoring dispatch routes each floor to its zone's car.
- **D** — the door-safety invariant: a car cannot move with doors open.
- **E** — the cost function's wrong-way penalty and how aging lowers it to prevent starvation.
