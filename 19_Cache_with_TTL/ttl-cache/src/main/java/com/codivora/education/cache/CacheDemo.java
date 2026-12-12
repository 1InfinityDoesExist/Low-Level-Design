package com.codivora.education.cache;

import com.codivora.education.cache.clock.ManualClock;
import com.codivora.education.cache.clock.SystemClock;
import com.codivora.education.cache.expiry.ActiveExpirySweeper;
import com.codivora.education.cache.policy.FifoEvictionPolicy;
import com.codivora.education.cache.policy.LruEvictionPolicy;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicBoolean;

public final class CacheDemo {
  private CacheDemo() {}

  public static void main(String[] args) throws InterruptedException {
    run();
  }

  public static void run() throws InterruptedException {
    basicAndLazyExpiryDrill();
    lazyLeaksActiveReclaimsDrill();
    lruEvictionDrill();
    evictExpiredBeforeLruDrill();
    removeIfSameSafetyDrill();
    strategySwapDrill();
    concurrentAccessDrill();
  }

  private static void basicAndLazyExpiryDrill() {
    section("1. set/get and lazy expiry (expired entry returns empty)");
    ManualClock clock = new ManualClock();
    TtlCache<String, String> cache = new TtlCache<>(10, new LruEvictionPolicy<>(), clock);
    cache.put("session:42", "user-data", Duration.ofSeconds(30));
    print("get at t=0    -> " + cache.get("session:42").orElse("<empty>"));
    clock.advance(Duration.ofSeconds(20));
    print("get at t=20s  -> " + cache.get("session:42").orElse("<empty>") + " (still alive)");
    clock.advance(Duration.ofSeconds(15));
    print(
        "get at t=35s  -> " + cache.get("session:42").orElse("<empty>") + " (past deadline, miss)");
  }

  private static void lazyLeaksActiveReclaimsDrill() {
    section("2. Lazy leaks untouched-expired; active sweep reclaims them");
    ManualClock clock = new ManualClock();
    TtlCache<String, String> cache = new TtlCache<>(10, new LruEvictionPolicy<>(), clock);
    cache.put("a", "1", Duration.ofSeconds(10));
    cache.put("b", "2", Duration.ofSeconds(10));
    cache.put("c", "3", Duration.ofSeconds(10));
    clock.advance(Duration.ofSeconds(15));
    cache.get("a");
    print("after 15s, only get(a) called -> size = " + cache.size() + " (b, c expired but linger)");
    int reclaimed = cache.evictExpired();
    print("active evictExpired() reclaimed " + reclaimed + " -> size = " + cache.size());
  }

  private static void lruEvictionDrill() {
    section("3. LRU eviction when over capacity");
    ManualClock clock = new ManualClock();
    TtlCache<String, String> cache = new TtlCache<>(3, new LruEvictionPolicy<>(), clock);
    List<String> evicted = new ArrayList<>();
    cache.addRemovalListener((key, value, cause) -> evicted.add(key + "/" + cause));
    cache.put("A", "1", Duration.ofHours(1));
    cache.put("B", "2", Duration.ofHours(1));
    cache.put("C", "3", Duration.ofHours(1));
    cache.get("A");
    cache.put("D", "4", Duration.ofHours(1));
    print("capacity 3; touched A then inserted D -> evicted " + evicted);
    print(
        "B present? "
            + cache.get("B").isPresent()
            + " (LRU victim), A/C/D present? "
            + cache.get("A").isPresent()
            + "/"
            + cache.get("C").isPresent()
            + "/"
            + cache.get("D").isPresent());
  }

  private static void evictExpiredBeforeLruDrill() {
    section("4. Full put frees an EXPIRED entry before the LRU victim");
    ManualClock clock = new ManualClock();
    TtlCache<String, String> cache = new TtlCache<>(3, new LruEvictionPolicy<>(), clock);
    List<String> evicted = new CopyOnWriteArrayList<>();
    cache.addRemovalListener((key, value, cause) -> evicted.add(key + "/" + cause));
    cache.put("A", "1", Duration.ofSeconds(5));
    cache.put("B", "2", Duration.ofHours(1));
    cache.put("C", "3", Duration.ofHours(1));
    cache.get("A");
    cache.get("B");
    clock.advance(Duration.ofSeconds(10));
    cache.put("D", "4", Duration.ofHours(1));
    print("A expired though C is the LRU tail -> evicted " + evicted);
    print(
        "A present? "
            + cache.get("A").isPresent()
            + " (expired freed), C present? "
            + cache.get("C").isPresent()
            + " (LRU tail kept)");
  }

  private static void removeIfSameSafetyDrill() {
    section("5. remove-if-same: a fresh re-put before the sweep survives");
    ManualClock clock = new ManualClock();
    TtlCache<String, String> cache = new TtlCache<>(10, new LruEvictionPolicy<>(), clock);
    cache.put("k", "v1", Duration.ofSeconds(5));
    clock.advance(Duration.ofSeconds(10));
    cache.put("k", "v2", Duration.ofHours(1));
    int reclaimed = cache.evictExpired();
    print("v1 expired, then re-put v2; evictExpired() removed " + reclaimed + " stale entries");
    print("get(k) -> " + cache.get("k").orElse("<empty>") + " (fresh value not dropped)");
  }

  private static void strategySwapDrill() {
    section("6. Strategy swap: FIFO policy ignores access recency");
    ManualClock clock = new ManualClock();
    TtlCache<String, String> cache = new TtlCache<>(2, new FifoEvictionPolicy<>(), clock);
    cache.put("A", "1", Duration.ofHours(1));
    cache.put("B", "2", Duration.ofHours(1));
    cache.get("A");
    cache.put("C", "3", Duration.ofHours(1));
    print(
        "FIFO capacity 2; touched A then inserted C -> A present? "
            + cache.get("A").isPresent()
            + " (first-in evicted despite access)");
  }

  private static void concurrentAccessDrill() throws InterruptedException {
    section("7. Thread-safe under concurrent get/put + background sweeper");
    TtlCache<String, String> core =
        new TtlCache<>(100, new LruEvictionPolicy<>(), new SystemClock());
    StatsCache<String, String> cache = new StatsCache<>(core);
    ActiveExpirySweeper<String, String> sweeper =
        new ActiveExpirySweeper<>(core, Duration.ofMillis(5), 20, 3);
    sweeper.start();
    AtomicBoolean failed = new AtomicBoolean(false);
    int threads = 8;
    int opsPerThread = 20000;
    List<Thread> workers = new ArrayList<>();
    for (int t = 0; t < threads; t++) {
      Thread worker = new Thread(() -> runWorkload(cache, opsPerThread, failed));
      workers.add(worker);
      worker.start();
    }
    for (Thread worker : workers) {
      worker.join();
    }
    sweeper.stop();
    CacheStats stats = cache.stats();
    print("8 threads x " + opsPerThread + " ops, capacity 100 -> exceptions? " + failed.get());
    print(
        "final size = "
            + cache.size()
            + " (<= capacity 100), puts "
            + stats.puts()
            + ", hits "
            + stats.hits()
            + ", misses "
            + stats.misses());
  }

  private static void runWorkload(StatsCache<String, String> cache, int ops, AtomicBoolean failed) {
    try {
      for (int i = 0; i < ops; i++) {
        String key = "k" + ThreadLocalRandom.current().nextInt(200);
        if (ThreadLocalRandom.current().nextBoolean()) {
          cache.put(key, "v", Duration.ofMillis(5));
        } else {
          cache.get(key);
        }
      }
    } catch (RuntimeException e) {
      failed.set(true);
    }
  }

  private static void section(String title) {
    System.out.println();
    System.out.println("=== " + title + " ===");
  }

  private static void print(String line) {
    System.out.println("  " + line);
  }
}
