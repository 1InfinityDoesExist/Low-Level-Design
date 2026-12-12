package com.codivora.education.paymentgw.retry;

import java.util.concurrent.ThreadLocalRandom;

public final class RetryPolicy {
  private final int maxAttempts;
  private final long baseDelayMillis;

  public RetryPolicy(int maxAttempts, long baseDelayMillis) {
    if (maxAttempts < 1) {
      throw new IllegalArgumentException("maxAttempts must be at least 1");
    }
    this.maxAttempts = maxAttempts;
    this.baseDelayMillis = baseDelayMillis;
  }

  public int maxAttempts() {
    return maxAttempts;
  }

  public void backoff(int attempt) {
    long exponential = baseDelayMillis * (1L << (attempt - 1));
    long jitter = ThreadLocalRandom.current().nextLong(baseDelayMillis + 1);
    sleep(exponential + jitter);
  }

  private void sleep(long millis) {
    try {
      Thread.sleep(millis);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
  }
}
