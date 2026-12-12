package com.codivora.education.ratelimiter;

import java.util.concurrent.atomic.AtomicLong;

public final class ManualClock implements Clock {
  private final AtomicLong nanos = new AtomicLong();

  @Override
  public long nowNanos() {
    return nanos.get();
  }

  public void advanceMillis(long millis) {
    nanos.addAndGet(millis * 1_000_000L);
  }

  public void setMillis(long millis) {
    nanos.set(millis * 1_000_000L);
  }
}
