package com.codivora.education.ratelimiter.slidingwindowlog;

import com.codivora.education.ratelimiter.Clock;
import com.codivora.education.ratelimiter.LimitConfig;
import com.codivora.education.ratelimiter.RateLimiter;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

public final class SlidingWindowLogLimiter implements RateLimiter {
  private final Map<String, RequestLog> logs = new ConcurrentHashMap<>();
  private final LimitConfig config;
  private final Clock clock;

  public SlidingWindowLogLimiter(LimitConfig config, Clock clock) {
    this.config = Objects.requireNonNull(config, "config");
    this.clock = Objects.requireNonNull(clock, "clock");
  }

  @Override
  public boolean allow(String clientId) {
    return logFor(clientId).tryAcquire();
  }

  public List<Long> snapshot(String clientId) {
    return logFor(clientId).snapshot();
  }

  @Override
  public String algorithm() {
    return "sliding-window-log";
  }

  private RequestLog logFor(String clientId) {
    return logs.computeIfAbsent(clientId, id -> new RequestLog(config, clock));
  }
}
