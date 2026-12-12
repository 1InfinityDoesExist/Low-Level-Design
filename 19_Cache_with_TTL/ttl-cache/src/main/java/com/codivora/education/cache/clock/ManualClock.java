package com.codivora.education.cache.clock;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicLong;

public final class ManualClock implements Clock {
  private final AtomicLong nanos = new AtomicLong();

  @Override
  public long nanoTime() {
    return nanos.get();
  }

  public void advance(Duration duration) {
    nanos.addAndGet(duration.toNanos());
  }
}
