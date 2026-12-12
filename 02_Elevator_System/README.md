# Elevator System — Spring Boot Examples

Low-level design of a multi-car elevator group controller, demonstrated as a runnable simulation.

## Modules

- `elevator-system` — the full design (State + Strategy + Observer) with a `main()` demo that traces
  the LOOK algorithm, nearest-car and sectoring dispatch, the door-safety invariant, and the
  starvation-aging cost function.

## Build

```
mvn -q -o compile
```

Then run the demo:

```
cd elevator-system
java -cp target/classes com.codivora.education.elevator.ElevatorDemo
```
