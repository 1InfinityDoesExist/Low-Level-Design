package com.codivora.education.lru.concurrent;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public final class ThreadSafeLruDemo {
  private ThreadSafeLruDemo() {}

  public static void main(String[] args) throws InterruptedException {
    getIsAWriterRace();
    coarseLockStaysConsistent();
    stripedRunsInParallel();
  }

  private static void getIsAWriterRace() throws InterruptedException {
    section("1. get() is a writer: naive read-modify-write loses updates");
    int total = runNaiveHitCounterRace();
    print(
        "two threads each add 1000 to a shared hit counter -> "
            + total
            + " (should be 2000; a lower value is a lost update, exactly the get()-reorder hazard)");
  }

  private static void coarseLockStaysConsistent() throws InterruptedException {
    section("2. Coarse lock over get AND put: cache stays consistent under contention");
    SynchronizedLruCache<Integer, Integer> cache = new SynchronizedLruCache<>(50);
    int threads = 8;
    int perThread = 500;
    CountDownLatch start = new CountDownLatch(1);
    List<Thread> workers = new ArrayList<>();
    for (int t = 0; t < threads; t++) {
      Thread worker =
          new Thread(
              () -> {
                await(start);
                for (int i = 0; i < perThread; i++) {
                  int key = i % 200;
                  cache.put(key, key);
                  cache.get(key);
                }
              });
      workers.add(worker);
      worker.start();
    }
    start.countDown();
    for (Thread worker : workers) {
      worker.join();
    }
    print(
        threads
            + " threads x "
            + perThread
            + " ops -> final size = "
            + cache.size()
            + " (never exceeds capacity 50, no corruption, no exception)");
  }

  private static void stripedRunsInParallel() {
    section("3. Striped cache: N segments with N locks -> parallelism, per-segment recency");
    StripedLruCache<Integer, Integer> cache = new StripedLruCache<>(64, 4);
    IntStream.range(0, 200).forEach(key -> cache.put(key, key));
    String distribution =
        IntStream.range(0, cache.segmentCount())
            .mapToObj(i -> "seg" + i + "=" + cache.segmentSize(i) + " ")
            .collect(Collectors.joining());
    print("keys 0..199 into 4 segments (cap 16 each) -> " + distribution.trim());
    print(
        "key 42 routes to segment "
            + cache.segmentOf(42)
            + "; recency is per-segment (a slightly approximate LRU, how real caches scale)");
  }

  private static int runNaiveHitCounterRace() throws InterruptedException {
    int[] counter = {0};
    CountDownLatch start = new CountDownLatch(1);
    Runnable bump =
        () -> {
          await(start);
          int current = counter[0];
          sleep();
          counter[0] = current + 1000;
        };
    Thread a = new Thread(bump);
    Thread b = new Thread(bump);
    a.start();
    b.start();
    start.countDown();
    a.join();
    b.join();
    return counter[0];
  }

  private static void sleep() {
    try {
      Thread.sleep(20L);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
  }

  private static void await(CountDownLatch latch) {
    try {
      latch.await();
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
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
