# Eviction Strategies (Strategy + DIP: LRU / LFU / FIFO)

Eviction answers one question - who leaves when the cache is full? - with different rules.
Put the rule behind an interface and the `Cache` depends on the abstraction, not a concrete
policy (Dependency Inversion). Swapping LRU for LFU is a one-line change; the cache never
changes (Open/Closed).

## What it demonstrates
- **`EvictionPolicy<K>`**: `recordAccess`, `recordInsert`, `evictCandidate` - the seam the
  `Cache<K,V>` calls on every get/put.
- **`LruPolicy`**: recency order (access moves the key to MRU); evicts the LRU key.
- **`FifoPolicy`**: insertion order only (access is a no-op); evicts the oldest inserted.
- **`LfuPolicy`** (LeetCode 460): `key -> freq` + `freq -> recency bucket` + a `minFreq`
  pointer; evicts the LRU key of the least-frequent bucket in O(1). The `minFreq` bump when a
  bucket empties is the detail that keeps eviction constant-time.
- **The payoff**: on the same access pattern the three policies evict different keys - LFU
  protects a popular key that LRU would drop.

## Run the trace demo (no server, self-terminating)
```
mvn -q -o compile
java -cp target/classes com.codivora.education.lru.EvictionStrategyDemo
```
