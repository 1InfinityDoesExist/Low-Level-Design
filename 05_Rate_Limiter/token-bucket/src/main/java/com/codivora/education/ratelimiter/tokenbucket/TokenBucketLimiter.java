package com.codivora.education.ratelimiter.tokenbucket;

import com.codivora.education.ratelimiter.Clock;
import com.codivora.education.ratelimiter.LimitConfig;
import com.codivora.education.ratelimiter.RateLimiter;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

public final class TokenBucketLimiter implements RateLimiter {
  private final Map<String, TokenBucket> buckets = new ConcurrentHashMap<>();
  private final LimitConfig config;
  private final Clock clock;

  public TokenBucketLimiter(LimitConfig config, Clock clock) {
    this.config = Objects.requireNonNull(config, "config");
    this.clock = Objects.requireNonNull(clock, "clock");
  }

  @Override
  public boolean allow(String clientId) {
    return bucketFor(clientId).tryConsume();
  }

  public double availableTokens(String clientId) {
    return bucketFor(clientId).availableTokens();
  }

  @Override
  public String algorithm() {
    return "token-bucket";
  }

  private TokenBucket bucketFor(String clientId) {
    return buckets.computeIfAbsent(clientId, id -> new TokenBucket(config, clock));
  }
}
