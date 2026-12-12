package com.codivora.education.scheduler.policy;

import java.time.Duration;

public final class FixedDelayPolicy implements NextRunPolicy {
  @Override
  public long nextRunNanos(long scheduledNanos, long finishedNanos, Duration period) {
    return finishedNanos + period.toNanos();
  }

  @Override
  public String label() {
    return "fixed-delay";
  }
}
