package com.codivora.education.ratelimiter.tokenbucket;

import com.codivora.education.ratelimiter.Clock;
import com.codivora.education.ratelimiter.LimitConfig;

final class TokenBucket {
  private final double ratePerSecond;
  private final double capacity;
  private final Clock clock;
  private double tokens;
  private long lastRefillNanos;

  TokenBucket(LimitConfig config, Clock clock) {
    this.ratePerSecond = config.permitsPerSecond();
    this.capacity = config.capacity();
    this.clock = clock;
    this.tokens = config.capacity();
    this.lastRefillNanos = clock.nowNanos();
  }

  synchronized boolean tryConsume() {
    refill();
    if (tokens >= 1.0) {
      tokens -= 1.0;
      return true;
    }
    return false;
  }

  synchronized double availableTokens() {
    refill();
    return tokens;
  }

  private void refill() {
    long now = clock.nowNanos();
    double elapsedSeconds = (now - lastRefillNanos) / 1e9;
    if (elapsedSeconds > 0) {
      tokens = Math.min(capacity, tokens + elapsedSeconds * ratePerSecond);
      lastRefillNanos = now;
    }
  }
}
