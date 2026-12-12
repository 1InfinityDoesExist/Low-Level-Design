package com.codivora.education.ratelimiter.fixedwindow;

import com.codivora.education.ratelimiter.Clock;
import com.codivora.education.ratelimiter.LimitConfig;

final class FixedWindowCounter {
  private final long windowMillis;
  private final long limit;
  private final Clock clock;
  private long windowIndex = -1L;
  private long count = 0L;

  FixedWindowCounter(LimitConfig config, Clock clock) {
    this.windowMillis = config.windowMillis();
    this.limit = config.capacity();
    this.clock = clock;
  }

  synchronized boolean tryAcquire() {
    long index = clock.nowMillis() / windowMillis;
    if (index != windowIndex) {
      windowIndex = index;
      count = 0L;
    }
    if (count < limit) {
      count++;
      return true;
    }
    return false;
  }
}
