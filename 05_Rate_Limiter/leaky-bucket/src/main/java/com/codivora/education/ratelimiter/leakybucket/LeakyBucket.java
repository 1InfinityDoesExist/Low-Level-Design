package com.codivora.education.ratelimiter.leakybucket;

import com.codivora.education.ratelimiter.Clock;
import com.codivora.education.ratelimiter.LimitConfig;

final class LeakyBucket {
  private final double leakRatePerSecond;
  private final double capacity;
  private final Clock clock;
  private double queued;
  private long lastLeakNanos;

  LeakyBucket(LimitConfig config, Clock clock) {
    this.leakRatePerSecond = config.permitsPerSecond();
    this.capacity = config.capacity();
    this.clock = clock;
    this.queued = 0.0;
    this.lastLeakNanos = clock.nowNanos();
  }

  synchronized boolean tryEnqueue() {
    leak();
    if (queued + 1.0 <= capacity) {
      queued += 1.0;
      return true;
    }
    return false;
  }

  synchronized double queued() {
    leak();
    return queued;
  }

  private void leak() {
    long now = clock.nowNanos();
    double elapsedSeconds = (now - lastLeakNanos) / 1e9;
    if (elapsedSeconds > 0) {
      queued = Math.max(0.0, queued - elapsedSeconds * leakRatePerSecond);
      lastLeakNanos = now;
    }
  }
}
