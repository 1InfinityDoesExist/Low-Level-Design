package com.codivora.education.ratelimiter.fixedwindow;

import com.codivora.education.ratelimiter.Clock;
import com.codivora.education.ratelimiter.LimitConfig;
import com.codivora.education.ratelimiter.RateLimiter;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

public final class FixedWindowLimiter implements RateLimiter {
  private final Map<String, FixedWindowCounter> counters = new ConcurrentHashMap<>();
  private final LimitConfig config;
  private final Clock clock;

  public FixedWindowLimiter(LimitConfig config, Clock clock) {
    this.config = Objects.requireNonNull(config, "config");
    this.clock = Objects.requireNonNull(clock, "clock");
  }

  @Override
  public boolean allow(String clientId) {
    return counters
        .computeIfAbsent(clientId, id -> new FixedWindowCounter(config, clock))
        .tryAcquire();
  }

  @Override
  public String algorithm() {
    return "fixed-window";
  }
}
