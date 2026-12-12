# LRU Cache (core: HashMap + doubly-linked list)

The canonical O(1) LRU: a `HashMap` (key -> node, instant lookup) glued to a doubly-linked
list (recency order, instant move-to-front and evict-from-tail).

## What it demonstrates
- **Generic `LruCache<K,V>`**: `HashMap<K, Node>` + a doubly-linked list with **sentinel
  head/tail** so insert/remove are branch-free (no null-checks). `get` and `put` are pure
  O(1): one map op plus a constant number of pointer splices.
- **`get` is a WRITE**: a hit moves its node to the front (marks it most-recently-used).
- **Eviction**: a `put` that overflows drops `tail.prev` (the LRU) from **both** the map and
  the list, so the two views never disagree; `put` returns the evicted key for the trace.
- **Why doubly-linked**: unlinking a node in O(1) needs `node.prev`; a singly-linked list
  would be O(n) to find the predecessor.
- **Edge cases**: capacity 1 (every put evicts), put on an existing key (update value AND
  move-to-front, no eviction/duplicate).
- **Built-in shortcut**: `LinkedHashMapLruCache` = `LinkedHashMap(accessOrder=true)` +
  `removeEldestEntry` (the five-line LRU) - same behaviour as the raw build.
- **TTL variant**: `TtlLruCache` gives each entry an `expiryAt`; a read past that time is a
  miss and the entry is swept (lazy expiry). An entry leaves by recency OR by age.

## Run the trace demo (no server, self-terminating)
```
mvn -q -o compile
java -cp target/classes com.codivora.education.lru.LruCacheDemo
```
