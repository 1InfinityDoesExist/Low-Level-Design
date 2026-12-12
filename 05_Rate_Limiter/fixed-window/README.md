# Fixed Window Counter (the cheapest, with the famous flaw)

Chop time into fixed windows; keep one counter per client per window; allow while
`count < limit`; hard-reset at each boundary. O(1) memory - one integer per client.

## What it demonstrates
- **The trace**: limit 5 / 1s - 5 ALLOW then DENY inside a window; the counter resets at the
  boundary and allows 5 again immediately.
- **The boundary-burst flaw**: firing the full limit at the end of one window and again at
  the start of the next lets 2x the limit through in a rolling window, yet each fixed window
  looks legal. This is exactly why the sliding-window family exists.
- **Atomicity corner**: the check-and-increment is `synchronized` per client, so 200
  concurrent requests admit exactly `limit`.

Implements the shared `RateLimiter` interface (Strategy + DIP); per-client state in a
`ConcurrentHashMap` via `computeIfAbsent`.

## Run the trace demo (no server, self-terminating)
```
mvn -q -o compile
java -cp target/classes:../rate-limiter-core/target/classes \
  com.codivora.education.ratelimiter.fixedwindow.FixedWindowDemo
```
