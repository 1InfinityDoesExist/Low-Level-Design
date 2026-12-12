package com.codivora.education.scheduler.task;

import com.codivora.education.scheduler.policy.NextRunPolicy;
import java.time.Duration;

public final class TaskFactory {
  private static final int DEFAULT_PRIORITY = 0;

  private TaskFactory() {}

  public static ScheduledTask oneOff(String name, Runnable body, long dueNanos) {
    return oneOff(name, body, dueNanos, DEFAULT_PRIORITY);
  }

  public static ScheduledTask oneOff(String name, Runnable body, long dueNanos, int priority) {
    return new ScheduledTask(name, body, dueNanos, Duration.ZERO, null, priority, 1, Duration.ZERO);
  }

  public static ScheduledTask retryable(
      String name, Runnable body, long dueNanos, int maxAttempts, Duration backoff) {
    return new ScheduledTask(
        name, body, dueNanos, Duration.ZERO, null, DEFAULT_PRIORITY, maxAttempts, backoff);
  }

  public static ScheduledTask recurring(
      String name, Runnable body, long firstDueNanos, Duration period, NextRunPolicy policy) {
    return new ScheduledTask(
        name, body, firstDueNanos, period, policy, DEFAULT_PRIORITY, 1, Duration.ZERO);
  }
}
