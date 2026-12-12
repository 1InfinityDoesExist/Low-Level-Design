# Cache with TTL (LLD)

Runnable module for the TTL-cache deep-dive: a generic `Cache<K, V>` = LRU (HashMap +
recency) **plus** a per-entry `expireAt` deadline, with lazy + active expiry and the
Redis-style sampling sweep.

## What it demonstrates
- **Core**: `TtlCache<K, V>` stores `CacheEntry(value, expireAtNanos)` in a
  `ConcurrentHashMap`. Every `get` asks the clock first (**lazy** expiry) and returns
  `Optional.empty()` for an expired entry (never stale data).
- **Absolute, monotonic deadlines**: `expireAt = clock.nanoTime() + ttl` computed once; the
  read is a single comparison. `Clock` is injected (`SystemClock`, `ManualClock`) so time
  is testable without sleeping.
- **Active reclaim**: `evictExpired()` (full pass) and `evictExpiredSampled()` (Redis's
  hybrid — sample ~20 keys, repeat while >25% expired, no O(n) scan), driven by a
  background `ActiveExpirySweeper`. Lazy alone leaks untouched-expired entries; active
  reclaims them.
- **TTL + LRU together (two eviction reasons)**: on a full `put` the cache frees an
  already-**expired** entry before evicting the **LRU** victim.
- **Strategy**: `EvictionPolicy` (`LruEvictionPolicy`, `FifoEvictionPolicy`) is swappable.
  **Decorator**: `StatsCache` adds hit/miss/put metrics. **Observer**: `RemovalListener`
  fires on every eviction with a `RemovalCause`.
- **Thread-safety**: `ConcurrentHashMap` + atomic **remove-if-same** (`map.remove(key,
  expected`) so the sweeper never drops a freshly re-`put` value; structural writes guarded
  by a lock; the LRU policy is internally synchronized.

## Run the trace demo (plain main, no server)
```
mvn -q -o compile
java -cp target/classes com.codivora.education.cache.CacheDemo
```

## Run via Spring Boot (same demo, self-terminating)
```
mvn -q -o spring-boot:run
```
