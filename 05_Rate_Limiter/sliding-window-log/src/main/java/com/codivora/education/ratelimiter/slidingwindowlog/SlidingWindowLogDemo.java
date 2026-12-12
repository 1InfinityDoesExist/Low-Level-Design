package com.codivora.education.ratelimiter.slidingwindowlog;

import com.codivora.education.ratelimiter.LimitConfig;
import com.codivora.education.ratelimiter.ManualClock;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.LongStream;

public final class SlidingWindowLogDemo {
  private SlidingWindowLogDemo() {}

  public static void main(String[] args) throws InterruptedException {
    exactRollingTrace();
    lastSlotRace();
  }

  private static void exactRollingTrace() {
    section("1. Exact rolling window (limit 3 / 10s): evict stale timestamps, count the rest");
    ManualClock clock = new ManualClock();
    SlidingWindowLogLimiter limiter =
        new SlidingWindowLogLimiter(LimitConfig.perWindow(3, 10_000L), clock);
    LongStream.of(0L, 1000L, 2000L, 3000L, 11_000L)
        .forEach(
            t -> {
              clock.setMillis(t);
              boolean allowed = limiter.allow("alice");
              print(
                  stamp(clock)
                      + " -> "
                      + (allowed ? "ALLOW" : "DENY ")
                      + " log(seconds)="
                      + seconds(limiter.snapshot("alice")));
            });
    print("no boundary flaw: the window slides continuously; cost is O(requests) memory");
  }

  private static void lastSlotRace() throws InterruptedException {
    section("2. Atomicity corner: limit 3, 200 concurrent requests -> exactly 3 allowed");
    ManualClock clock = new ManualClock();
    clock.setMillis(50_000);
    SlidingWindowLogLimiter limiter =
        new SlidingWindowLogLimiter(LimitConfig.perWindow(3, 10_000L), clock);
    int threads = 200;
    AtomicInteger allowed = new AtomicInteger();
    CountDownLatch start = new CountDownLatch(1);
    CountDownLatch done = new CountDownLatch(threads);
    for (int i = 0; i < threads; i++) {
      new Thread(
              () -> {
                await(start);
                if (limiter.allow("bob")) {
                  allowed.incrementAndGet();
                }
                done.countDown();
              })
          .start();
    }
    start.countDown();
    done.await();
    print("allowed = " + allowed.get() + " (synchronized evict-count-append, never over-admits)");
  }

  private static String seconds(List<Long> millis) {
    return millis.stream().map(ms -> String.valueOf(ms / 1000L)).toList().toString();
  }

  private static String stamp(ManualClock clock) {
    return String.format("t=%2.0fs", clock.nowMillis() / 1000.0);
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
