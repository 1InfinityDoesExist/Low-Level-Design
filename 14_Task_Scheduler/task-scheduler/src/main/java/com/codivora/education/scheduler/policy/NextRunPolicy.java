package com.codivora.education.scheduler.policy;

import java.time.Duration;

public interface NextRunPolicy {
  long nextRunNanos(long scheduledNanos, long finishedNanos, Duration period);

  String label();
}
