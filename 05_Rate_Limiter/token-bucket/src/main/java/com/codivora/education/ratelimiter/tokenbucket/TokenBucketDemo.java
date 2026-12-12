package com.codivora.education.ratelimiter.tokenbucket;

import com.codivora.education.ratelimiter.LimitConfig;
import com.codivora.education.ratelimiter.ManualClock;
import com.codivora.education.ratelimiter.SystemNanoClock;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;

public final class TokenBucketDemo {
  private TokenBucketDemo() {}

  public static void main(String[] args) throws InterruptedException {
    burstThenThrottle();
    lastTokenRace();
  }

  private static void burstThenThrottle() {
    section("1. Burst then throttle (capacity N=5, refill r=2/sec, lazy refill)");
    ManualClock clock = new ManualClock();
    TokenBucketLimiter limiter = new TokenBucketLimiter(LimitConfig.tokenBucket(2.0, 5), clock);
    IntStream.rangeClosed(1, 6)
        .forEach(i -> print(stamp(clock) + " req" + i + " -> " + verdict(limiter.allow("alice"))));
    clock.advanceMillis(500);
    print(stamp(clock) + " earned 1 token -> " + verdict(limiter.allow("alice")));
    clock.advanceMillis(500);
    print(
        stamp(clock)
            + " earned 1 token -> "
            + verdict(limiter.allow("alice"))
            + " (settled to the sustained 2/sec)");
  }

  private static void lastTokenRace() throws InterruptedException {
    section("2. Atomicity corner: 1 token, 200 concurrent requests -> exactly 1 allowed");
    TokenBucketLimiter limiter =
        new TokenBucketLimiter(LimitConfig.tokenBucket(0.0, 1), new SystemNanoClock());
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
    print("allowed = " + allowed.get() + " (synchronized check-and-decrement, never over-admits)");
  }

  private static String stamp(ManualClock clock) {
    return String.format("t=%.1fs", clock.nowMillis() / 1000.0);
  }

  private static String verdict(boolean allowed) {
    return allowed ? "ALLOW" : "DENY";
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
