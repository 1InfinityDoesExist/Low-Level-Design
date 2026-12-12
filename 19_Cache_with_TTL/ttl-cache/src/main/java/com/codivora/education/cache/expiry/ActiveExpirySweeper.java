package com.codivora.education.cache.expiry;

import com.codivora.education.cache.TtlCache;
import java.time.Duration;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public final class ActiveExpirySweeper<K, V> {
  private final TtlCache<K, V> cache;
  private final Duration interval;
  private final int sampleSize;
  private final int maxRounds;
  private ScheduledExecutorService executor;

  public ActiveExpirySweeper(
      TtlCache<K, V> cache, Duration interval, int sampleSize, int maxRounds) {
    this.cache = cache;
    this.interval = interval;
    this.sampleSize = sampleSize;
    this.maxRounds = maxRounds;
  }

  public void start() {
    executor =
        Executors.newSingleThreadScheduledExecutor(
            runnable -> {
              Thread thread = new Thread(runnable, "ttl-cache-sweeper");
              thread.setDaemon(true);
              return thread;
            });
    long period = Math.max(interval.toMillis(), 1L);
    executor.scheduleAtFixedRate(
        () -> cache.evictExpiredSampled(sampleSize, maxRounds),
        period,
        period,
        TimeUnit.MILLISECONDS);
  }

  public void stop() {
    if (executor != null) {
      executor.shutdownNow();
    }
  }
}
