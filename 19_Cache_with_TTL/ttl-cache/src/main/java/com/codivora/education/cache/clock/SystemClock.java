package com.codivora.education.cache.clock;

public final class SystemClock implements Clock {
  @Override
  public long nanoTime() {
    return System.nanoTime();
  }
}
