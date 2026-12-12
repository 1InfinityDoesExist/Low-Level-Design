package com.codivora.education.ratelimiter.leakybucket;

import com.codivora.education.ratelimiter.LimitConfig;
import com.codivora.education.ratelimiter.ManualClock;
import com.codivora.education.ratelimiter.SystemNanoClock;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;

public final class LeakyBucketDemo {
  private LeakyBucketDemo() {}

  public static void main(String[] args) throws InterruptedException {
    absorbThenDrain();
    overflowRace();
  }

  private static void absorbThenDrain() {
    section("1. Absorb burst then leak steadily (queue Q=5, leak L=2/sec)");
    ManualClock clock = new ManualClock();
    LeakyBucketLimiter limiter = new LeakyBucketLimiter(new LimitConfig(2.0, 5, 1000L), clock);
    IntStream.rangeClosed(1, 6)
        .forEach(
            i -> {
              boolean allowed = limiter.allow("alice");
              print(
                  stamp(clock)
                      + " req"
                      + i
                      + " -> "
                      + verdict(allowed)
                      + " (queued="
                      + fmt(limiter.queued("alice"))
                      + ")");
            });
    clock.advanceMillis(500);
    print(
        stamp(clock)
            + " one leaked out -> "
            + verdict(limiter.allow("alice"))
            + " (queued="
            + fmt(limiter.queued("alice"))
            + ")");
    clock.advanceMillis(500);
    print(
        stamp(clock)
            + " one leaked out -> "
            + verdict(limiter.allow("alice"))
            + " (queued="
            + fmt(limiter.queued("alice"))
            + ")");
    print("contrast: token bucket would let the whole burst out at once; leaky smooths it");
  }

  private static void overflowRace() throws InterruptedException {
    section("2. Atomicity corner: queue of 1, 200 concurrent requests -> exactly 1 allowed");
    LeakyBucketLimiter limiter =
        new LeakyBucketLimiter(new LimitConfig(0.001, 1, 1000L), new SystemNanoClock());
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
    print("allowed = " + allowed.get() + " (synchronized enqueue, no overflow over-admit)");
  }

  private static String stamp(ManualClock clock) {
    return String.format("t=%.1fs", clock.nowMillis() / 1000.0);
  }

  private static String fmt(double value) {
    return String.format("%.1f", value);
  }

  private static String verdict(boolean allowed) {
    return allowed ? "ALLOW" : "DROP ";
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
