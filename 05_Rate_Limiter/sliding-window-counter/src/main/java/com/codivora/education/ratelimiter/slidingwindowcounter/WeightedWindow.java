package com.codivora.education.ratelimiter.slidingwindowcounter;

import com.codivora.education.ratelimiter.Clock;
import com.codivora.education.ratelimiter.LimitConfig;

final class WeightedWindow {
  private final long windowMillis;
  private final long limit;
  private final Clock clock;
  private long currentIndex = -1L;
  private long currentCount = 0L;
  private long previousCount = 0L;

  WeightedWindow(LimitConfig config, Clock clock) {
    this.windowMillis = config.windowMillis();
    this.limit = config.capacity();
    this.clock = clock;
  }

  synchronized boolean tryAcquire() {
    roll();
    if (estimateInternal() < limit) {
      currentCount++;
      return true;
    }
    return false;
  }

  synchronized double estimate() {
    roll();
    return estimateInternal();
  }

  private void roll() {
    long index = clock.nowMillis() / windowMillis;
    if (index == currentIndex) {
      return;
    }
    previousCount = index == currentIndex + 1 ? currentCount : 0L;
    currentCount = 0L;
    currentIndex = index;
  }

  private double estimateInternal() {
    long elapsedInCurrent = clock.nowMillis() - currentIndex * windowMillis;
    double overlap = (double) (windowMillis - elapsedInCurrent) / windowMillis;
    return currentCount + previousCount * overlap;
  }
}
