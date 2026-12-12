package com.codivora.education.ratelimiter.slidingwindowlog;

import com.codivora.education.ratelimiter.Clock;
import com.codivora.education.ratelimiter.LimitConfig;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

final class RequestLog {
  private final long windowMillis;
  private final long limit;
  private final Clock clock;
  private final Deque<Long> timestamps = new ArrayDeque<>();

  RequestLog(LimitConfig config, Clock clock) {
    this.windowMillis = config.windowMillis();
    this.limit = config.capacity();
    this.clock = clock;
  }

  synchronized boolean tryAcquire() {
    long now = clock.nowMillis();
    evictOlderThanWindow(now);
    if (timestamps.size() < limit) {
      timestamps.addLast(now);
      return true;
    }
    return false;
  }

  synchronized List<Long> snapshot() {
    return new ArrayList<>(timestamps);
  }

  private void evictOlderThanWindow(long now) {
    long cutoff = now - windowMillis;
    while (!timestamps.isEmpty() && timestamps.peekFirst() < cutoff) {
      timestamps.pollFirst();
    }
  }
}
