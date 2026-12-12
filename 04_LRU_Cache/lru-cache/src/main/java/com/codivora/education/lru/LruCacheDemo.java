package com.codivora.education.lru;

import com.codivora.education.lru.core.LinkedHashMapLruCache;
import com.codivora.education.lru.core.LruCache;
import com.codivora.education.lru.core.TtlLruCache;
import java.util.concurrent.atomic.AtomicLong;

public final class LruCacheDemo {
  private LruCacheDemo() {}

  public static void main(String[] args) {
    canonicalTrace();
    getIsAWrite();
    capacityOneEdge();
    putOnExistingKey();
    linkedHashMapVariant();
    ttlLazyExpiry();
  }

  private static void canonicalTrace() {
    section("1. Canonical trace (capacity 2): map + doubly-linked list, evict tail");
    LruCache<String, Integer> cache = new LruCache<>(2);
    cache.put("A", 1);
    print("put(A,1) -> recency MRU..LRU = " + cache.recencyOrder());
    cache.put("B", 2);
    print("put(B,2) -> recency MRU..LRU = " + cache.recencyOrder());
    print("get(A)   -> " + cache.get("A").orElse(-1) + ", recency = " + cache.recencyOrder());
    cache.put("C", 3).ifPresent(evicted -> print("put(C,3) EVICTED LRU = " + evicted));
    print("final recency = " + cache.recencyOrder() + " (B was tail.prev)");
  }

  private static void getIsAWrite() {
    section("2. get() is a WRITE: it moves the touched key to the front");
    LruCache<String, Integer> cache = new LruCache<>(3);
    cache.put("A", 1);
    cache.put("B", 2);
    cache.put("C", 3);
    print("before get -> " + cache.recencyOrder());
    cache.get("A");
    print("after get(A) -> " + cache.recencyOrder() + " (A jumped to MRU, recency mutated)");
  }

  private static void capacityOneEdge() {
    section("3. Capacity-1 edge: every new key evicts the previous one");
    LruCache<String, Integer> cache = new LruCache<>(1);
    cache.put("A", 1);
    cache.put("B", 2).ifPresent(evicted -> print("put(B,2) evicted " + evicted));
    print("get(A) -> " + describe(cache.get("A").orElse(null)));
    print("get(B) -> " + describe(cache.get("B").orElse(null)));
  }

  private static void putOnExistingKey() {
    section("4. put on an existing key: update value AND move to front (no eviction)");
    LruCache<String, Integer> cache = new LruCache<>(2);
    cache.put("A", 1);
    cache.put("B", 2);
    cache.put("A", 99);
    print(
        "put(A,99) -> value get(A)="
            + cache.get("A").orElse(-1)
            + ", recency = "
            + cache.recencyOrder()
            + ", size = "
            + cache.size());
  }

  private static void linkedHashMapVariant() {
    section("5. Built-in: LinkedHashMap(accessOrder=true) + removeEldestEntry");
    LinkedHashMapLruCache<String, Integer> cache = new LinkedHashMapLruCache<>(2);
    cache.put("A", 1);
    cache.put("B", 2);
    cache.get("A");
    cache.put("C", 3);
    print("keys eldest..newest = " + cache.keySet() + " (B auto-evicted, same result as raw)");
  }

  private static void ttlLazyExpiry() {
    section("6. TTL variant: an entry leaves by recency OR by age (lazy expiry)");
    AtomicLong now = new AtomicLong(0L);
    TtlLruCache<String, Integer> cache = new TtlLruCache<>(2, 5L, now::get);
    cache.put("A", 1);
    print("t=0 put(A) ttl=5 -> get(A) = " + describe(cache.get("A").orElse(null)));
    now.set(7L);
    print("t=7 get(A) = " + describe(cache.get("A").orElse(null)) + " (expired by age)");
    print("size after expiry sweep on read = " + cache.size());
  }

  private static String describe(Integer value) {
    return value == null ? "MISS" : value.toString();
  }

  private static void section(String title) {
    System.out.println();
    System.out.println("=== " + title + " ===");
  }

  private static void print(String line) {
    System.out.println("  " + line);
  }
}
