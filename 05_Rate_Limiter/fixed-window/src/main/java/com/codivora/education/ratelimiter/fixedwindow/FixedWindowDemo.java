package com.codivora.education.ratelimiter.fixedwindow;

import com.codivora.education.ratelimiter.LimitConfig;
import com.codivora.education.ratelimiter.ManualClock;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

public final class FixedWindowDemo {
  private FixedWindowDemo() {}

  public static void main(String[] args) throws InterruptedException {
    boundaryBurstFlaw();
    lastSlotRace();
  }

  private static void boundaryBurstFlaw() {
    section("1. Fixed window (limit 5 / 1s) and the boundary-burst flaw");
    ManualClock clock = new ManualClock();
    FixedWindowLimiter limiter = new FixedWindowLimiter(LimitConfig.perWindow(5, 1000L), clock);

    clock.setMillis(900);
    int windowA = fire(limiter, clock, 6);
    print("window [0,1s): " + windowA + " allowed at t=0.9s (6th denied)");

    clock.setMillis(1100);
    int windowB = fire(limiter, clock, 5);
    print("window [1s,2s): " + windowB + " allowed at t=1.1s (counter hard-reset)");

    print(
        "rolling 60s-style view t=0.9s..1.1s saw "
            + (windowA + windowB)
            + " allowed in 0.2s = 2x the limit -> the boundary burst");
  }

  private static void lastSlotRace() throws InterruptedException {
    section("2. Atomicity corner: limit 5, 200 concurrent requests -> exactly 5 allowed");
    ManualClock clock = new ManualClock();
    clock.setMillis(10_000);
    FixedWindowLimiter limiter = new FixedWindowLimiter(LimitConfig.perWindow(5, 1000L), clock);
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
    print("allowed = " + allowed.get() + " (synchronized increment, never exceeds the limit)");
  }

  private static int fire(FixedWindowLimiter limiter, ManualClock clock, int count) {
    int allowed = 0;
    for (int i = 1; i <= count; i++) {
      boolean ok = limiter.allow("alice");
      if (ok) {
        allowed++;
      }
      print(stamp(clock) + " req" + i + " -> " + (ok ? "ALLOW" : "DENY"));
    }
    return allowed;
  }

  private static String stamp(ManualClock clock) {
    return String.format("t=%.1fs", clock.nowMillis() / 1000.0);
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
