package com.codivora.education.ratelimiter;

public interface Clock {
  long nowNanos();

  default long nowMillis() {
    return nowNanos() / 1_000_000L;
  }
}
