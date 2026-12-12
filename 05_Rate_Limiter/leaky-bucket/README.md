# Leaky Bucket (the smooth-output cousin)

Requests pour into a FIFO queue of capacity `Q` and drain at a fixed leak rate `L`, no
matter how spiky the input. A full queue drops the overflow. Output is perfectly steady -
the opposite shaping choice from token bucket.

## What it demonstrates
- **Lazy leak**: like lazy refill, the drained amount is computed from elapsed time at check
  time (`queued = max(0, queued - elapsed * L)`) - no timer thread. A `ManualClock` makes
  the trace deterministic.
- **Absorb then drain**: `Q=5`, `L=2/sec` - a burst of 6 fills the queue (5 ALLOW, 1 DROP),
  then one slot frees every 0.5s.
- **Token vs leaky**: token bucket lets the burst leave immediately (spiky output); leaky
  bucket forces a metronome-steady output at the cost of queueing delay.
- **Atomicity corner**: `synchronized` enqueue per bucket - 200 concurrent requests at a
  size-1 queue admit exactly 1.

Implements the shared `RateLimiter` interface (Strategy + DIP); per-client state in a
`ConcurrentHashMap` via `computeIfAbsent`.

## Run the trace demo (no server, self-terminating)
```
mvn -q -o compile
java -cp target/classes:../rate-limiter-core/target/classes \
  com.codivora.education.ratelimiter.leakybucket.LeakyBucketDemo
```
