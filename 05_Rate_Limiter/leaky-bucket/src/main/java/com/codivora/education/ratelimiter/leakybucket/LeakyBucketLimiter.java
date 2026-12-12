package com.codivora.education.ratelimiter.leakybucket;

import com.codivora.education.ratelimiter.Clock;
import com.codivora.education.ratelimiter.LimitConfig;
import com.codivora.education.ratelimiter.RateLimiter;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

public final class LeakyBucketLimiter implements RateLimiter {
  private final Map<String, LeakyBucket> buckets = new ConcurrentHashMap<>();
  private final LimitConfig config;
  private final Clock clock;

  public LeakyBucketLimiter(LimitConfig config, Clock clock) {
    this.config = Objects.requireNonNull(config, "config");
    this.clock = Objects.requireNonNull(clock, "clock");
  }

  @Override
  public boolean allow(String clientId) {
    return bucketFor(clientId).tryEnqueue();
  }

  public double queued(String clientId) {
    return bucketFor(clientId).queued();
  }

  @Override
  public String algorithm() {
    return "leaky-bucket";
  }

  private LeakyBucket bucketFor(String clientId) {
    return buckets.computeIfAbsent(clientId, id -> new LeakyBucket(config, clock));
  }
}
