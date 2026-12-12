package com.codivora.education.ratelimiter;

public final class SystemNanoClock implements Clock {
  @Override
  public long nowNanos() {
    return System.nanoTime();
  }
}
