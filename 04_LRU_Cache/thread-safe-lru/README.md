# Thread-safe LRU (coarse lock + striped)

`get()` is a WRITE - it reorders recency - so two `get`s on the same key are two writers
racing on the same pointers. A cache that only locks `put` is buggy.

## What it demonstrates
- **`SynchronizedLruCache`**: one `ReentrantLock` over `get` AND `put` (and `size`) wrapping
  the raw `LruCache`. Correct, simple; serializes every op. The demo hammers it with 8
  threads and shows the invariant holds (size never exceeds capacity, no corruption).
- **`StripedLruCache`**: `N` independent segments, each its own lock + map + DLL, key routed
  by `floorMod(hash, N)`. `N` threads on different segments proceed in parallel; the
  trade-off is that recency is now per-segment (a slightly approximate LRU) - the path real
  caches (Redis sampled-LRU, Caffeine W-TinyLFU) take to beat the global-list bottleneck.
- **The race**: a naive read-modify-write hit counter loses updates - the same hazard as an
  unguarded `get()` reordering the recency list.

## Run the trace demo (no server, self-terminating)
```
mvn -q -o compile
java -cp target/classes:../lru-cache/target/classes \
  com.codivora.education.lru.concurrent.ThreadSafeLruDemo
```
