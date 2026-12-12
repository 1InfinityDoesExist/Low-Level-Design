# Token Bucket (the default rate limiter)

A bucket holds up to `N` tokens (burst capacity) and refills at `r` tokens/sec (sustained
rate). Every request spends 1 token; empty bucket -> reject. A full bucket drains in one
instant, so a client may burst `N`, then settles to `r/sec`.

## What it demonstrates
- **Lazy refill (no timer thread)**: tokens owed are computed from elapsed time at check
  time - `tokens = min(N, tokens + elapsed * r)` - so state is two numbers per client and
  there is no per-client timer. A `ManualClock` makes the trace deterministic.
- **Burst then throttle**: capacity 5, rate 2/sec - 5 immediate ALLOWs, the 6th DENY, then
  one ALLOW per 0.5s as tokens drip back.
- **The atomicity corner**: `tryConsume()` is `synchronized` per bucket, so the
  check-and-decrement is one indivisible step. The demo fires 200 concurrent requests at a
  1-token bucket and exactly 1 is allowed (no last-token over-admit).
- **Per-client state**: `ConcurrentHashMap<String, TokenBucket>` created atomically with
  `computeIfAbsent`; per-bucket locking means different clients never contend.

Implements the shared `RateLimiter` interface (Strategy + DIP). At scale the same
check-refill-spend moves into a Redis Lua script (the distributed HLD variant).

## Run the trace demo (no server, self-terminating)
```
mvn -q -o compile
java -cp target/classes:../rate-limiter-core/target/classes \
  com.codivora.education.ratelimiter.tokenbucket.TokenBucketDemo
```
