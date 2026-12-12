package com.codivora.education.ratelimiter;

public record LimitConfig(double permitsPerSecond, long capacity, long windowMillis) {
  public LimitConfig {
    if (permitsPerSecond < 0) {
      throw new IllegalArgumentException("permitsPerSecond must be >= 0");
    }
    if (capacity < 1) {
      throw new IllegalArgumentException("capacity must be >= 1");
    }
    if (windowMillis < 1) {
      throw new IllegalArgumentException("windowMillis must be >= 1");
    }
  }

  public static LimitConfig tokenBucket(double permitsPerSecond, long burstCapacity) {
    return new LimitConfig(permitsPerSecond, burstCapacity, 1000L);
  }

  public static LimitConfig perWindow(long limit, long windowMillis) {
    return new LimitConfig((double) limit * 1000.0 / windowMillis, limit, windowMillis);
  }
}
