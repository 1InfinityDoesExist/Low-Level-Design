# Cache with TTL — Spring Boot Examples

Aggregator for the TTL-cache LLD deep-dive.

- **ttl-cache** — generic `Cache<K, V>` = LRU + per-entry `expireAt`; lazy expiry on read,
  active/Redis-sampling reclaim via a background sweeper, TTL+LRU dual eviction, swappable
  eviction Strategy, `StatsCache` Decorator, `RemovalListener` Observer, and a thread-safe
  `ConcurrentHashMap` + remove-if-same core.

```
mvn -q -o compile
java -cp ttl-cache/target/classes com.codivora.education.cache.CacheDemo
```
