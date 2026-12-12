package com.codivora.education.ratelimiter.slidingwindowcounter;

import com.codivora.education.ratelimiter.LimitConfig;
import com.codivora.education.ratelimiter.ManualClock;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

public final class SlidingWindowCounterDemo {
  private SlidingWindowCounterDemo() {}

  public static void main(String[] args) throws InterruptedException {
    weightedEstimateFormula();
    boundaryBurstIsBlocked();
    lastSlotRace();
  }

  private static void weightedEstimateFormula() {
    section("1. Weighted estimate = curr + prev x (window - elapsed)/window (limit 100/min)");
    ManualClock clock = new ManualClock();
    SlidingWindowCounterLimiter limiter =
        new SlidingWindowCounterLimiter(LimitConfig.perWindow(100, 60_000L), clock);
    clock.setMillis(0);
    for (int i = 0; i < 80; i++) {
      limiter.allow("alice");
    }
    print("previous window [12:00,12:01) recorded 80 requests");
    clock.setMillis(90_000);
    for (int i = 0; i < 30; i++) {
      limiter.allow("alice");
    }
    print("now 12:01:30 (30s in), current count = 30, overlap = 0.5");
    print("estimate = 30 + 80 x 0.5 = " + fmt(limiter.estimate("alice")) + " (< 100 -> ALLOW)");
  }

  private static void boundaryBurstIsBlocked() {
    section("2. Boundary burst is smoothed away (limit 5 / 1s)");
    ManualClock clock = new ManualClock();
    SlidingWindowCounterLimiter limiter =
        new SlidingWindowCounterLimiter(LimitConfig.perWindow(5, 1000L), clock);
    clock.setMillis(900);
    int windowA = fire(limiter, 6);
    print("window [0,1s) at t=0.9s -> " + windowA + " allowed");
    clock.setMillis(1001);
    int windowB = fire(limiter, 5);
    print(
        "window [1s,2s) at t=1.001s -> "
            + windowB
            + " allowed (previous window still weighs ~0.999; fixed window would allow all 5)");
  }

  private static void lastSlotRace() throws InterruptedException {
    section("3. Atomicity corner: limit 5, 200 concurrent requests -> exactly 5 allowed");
    ManualClock clock = new ManualClock();
    clock.setMillis(500_000);
    SlidingWindowCounterLimiter limiter =
        new SlidingWindowCounterLimiter(LimitConfig.perWindow(5, 1000L), clock);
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
    print("allowed = " + allowed.get() + " (synchronized estimate-and-increment)");
  }

  private static int fire(SlidingWindowCounterLimiter limiter, int count) {
    int allowed = 0;
    for (int i = 0; i < count; i++) {
      if (limiter.allow("alice")) {
        allowed++;
      }
    }
    return allowed;
  }

  private static String fmt(double value) {
    return String.format("%.1f", value);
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
