# Sliding Window Counter (the interview favourite)

The hybrid that gets ~95% of the log's accuracy at O(1) memory: keep just two counters per
client (previous window, current window) and blend them by how far the clock has moved.

```
estimate = current_count + previous_count * (window - elapsed_in_current) / window
allow if estimate < limit
```

## What it demonstrates
- **The formula**: limit 100/min, previous minute = 80, now 30s into the current minute,
  current = 30 -> estimate = 30 + 80 x 0.5 = 70 < 100 -> ALLOW (reproduces the PDF exactly).
- **Boundary-burst fix**: limit 5/1s - a burst 1ms into the new window is blocked almost
  immediately because the previous window still weighs ~0.999, unlike fixed window which
  would let the full limit through. A dimmer, not a switch.
- **O(1) memory**: two integers per client - what Cloudflare-class edge gateways run.
- **Atomicity corner**: the estimate-and-increment is `synchronized` per client.

Implements the shared `RateLimiter` interface (Strategy + DIP); per-client state in a
`ConcurrentHashMap` via `computeIfAbsent`.

## Run the trace demo (no server, self-terminating)
```
mvn -q -o compile
java -cp target/classes:../rate-limiter-core/target/classes \
  com.codivora.education.ratelimiter.slidingwindowcounter.SlidingWindowCounterDemo
```
