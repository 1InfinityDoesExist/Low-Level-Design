package com.codivora.education.ratelimiter.slidingwindowcounter;

import com.codivora.education.ratelimiter.Clock;
import com.codivora.education.ratelimiter.LimitConfig;
import com.codivora.education.ratelimiter.RateLimiter;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

public final class SlidingWindowCounterLimiter implements RateLimiter {
  private final Map<String, WeightedWindow> windows = new ConcurrentHashMap<>();
  private final LimitConfig config;
  private final Clock clock;

  public SlidingWindowCounterLimiter(LimitConfig config, Clock clock) {
    this.config = Objects.requireNonNull(config, "config");
    this.clock = Objects.requireNonNull(clock, "clock");
  }

  @Override
  public boolean allow(String clientId) {
    return windowFor(clientId).tryAcquire();
  }

  public double estimate(String clientId) {
    return windowFor(clientId).estimate();
  }

  @Override
  public String algorithm() {
    return "sliding-window-counter";
  }

  private WeightedWindow windowFor(String clientId) {
    return windows.computeIfAbsent(clientId, id -> new WeightedWindow(config, clock));
  }
}
