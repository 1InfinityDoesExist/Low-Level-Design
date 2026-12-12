# Sliding Window Log (exact, but O(memory) per client)

Keep a sorted log of timestamps per client. On each request: evict everything older than
`now - window`, count what remains, allow (and append `now`) if under the limit. The window
slides continuously, so there is no boundary flaw at all - it is the accuracy gold standard.

## What it demonstrates
- **The trace**: limit 3 / 10s - ALLOW at t=0,1,2s; DENY at t=3s (log full); at t=11s the
  t=0 entry ages out so the request is ALLOWed again.
- **The cost**: memory is O(requests in the window) per client - a client doing 10k
  requests/window stores 10k timestamps. Multiply by millions of clients and it dies; that
  is why the sliding-window-counter exists.
- **Atomicity corner**: the evict-count-append is `synchronized` per client, so 200
  concurrent requests admit exactly `limit`.

Implements the shared `RateLimiter` interface (Strategy + DIP); per-client state in a
`ConcurrentHashMap` via `computeIfAbsent`.

## Run the trace demo (no server, self-terminating)
```
mvn -q -o compile
java -cp target/classes:../rate-limiter-core/target/classes \
  com.codivora.education.ratelimiter.slidingwindowlog.SlidingWindowLogDemo
```
