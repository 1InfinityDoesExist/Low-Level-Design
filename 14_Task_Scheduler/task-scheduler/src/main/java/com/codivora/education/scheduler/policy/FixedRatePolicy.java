package com.codivora.education.scheduler.policy;

import java.time.Duration;

public final class FixedRatePolicy implements NextRunPolicy {
  @Override
  public long nextRunNanos(long scheduledNanos, long finishedNanos, Duration period) {
    return scheduledNanos + period.toNanos();
  }

  @Override
  public String label() {
    return "fixed-rate";
  }
}
