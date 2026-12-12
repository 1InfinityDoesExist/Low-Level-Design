package com.codivora.education.scheduler.task;

import com.codivora.education.scheduler.policy.NextRunPolicy;
import java.time.Duration;
import java.util.Objects;
import java.util.concurrent.Delayed;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

public final class ScheduledTask implements Delayed {
  private static final AtomicLong SEQUENCE = new AtomicLong();

  private final long id;
  private final String name;
  private final Runnable body;
  private final Duration period;
  private final NextRunPolicy policy;
  private final int priority;
  private final int maxAttempts;
  private final Duration retryBackoff;
  private final AtomicLong dueNanos;
  private final AtomicInteger attempts = new AtomicInteger();
  private final AtomicReference<TaskStatus> status = new AtomicReference<>(TaskStatus.SCHEDULED);

  ScheduledTask(
      String name,
      Runnable body,
      long firstDueNanos,
      Duration period,
      NextRunPolicy policy,
      int priority,
      int maxAttempts,
      Duration retryBackoff) {
    this.id = SEQUENCE.incrementAndGet();
    this.name = Objects.requireNonNull(name, "name");
    this.body = Objects.requireNonNull(body, "body");
    this.period = Objects.requireNonNull(period, "period");
    this.retryBackoff = Objects.requireNonNull(retryBackoff, "retryBackoff");
    if (maxAttempts < 1) {
      throw new IllegalArgumentException("maxAttempts must be >= 1");
    }
    if (!period.isZero() && policy == null) {
      throw new IllegalArgumentException("recurring task requires a next-run policy");
    }
    if (retryBackoff.isNegative()) {
      throw new IllegalArgumentException("retryBackoff must not be negative");
    }
    this.policy = policy;
    this.priority = priority;
    this.maxAttempts = maxAttempts;
    this.dueNanos = new AtomicLong(firstDueNanos);
  }

  public long id() {
    return id;
  }

  public String name() {
    return name;
  }

  public Runnable body() {
    return body;
  }

  public Duration period() {
    return period;
  }

  public NextRunPolicy policy() {
    return policy;
  }

  public int priority() {
    return priority;
  }

  public int maxAttempts() {
    return maxAttempts;
  }

  public Duration retryBackoff() {
    return retryBackoff;
  }

  public boolean recurring() {
    return !period.isZero();
  }

  public long dueNanos() {
    return dueNanos.get();
  }

  public void reArmTo(long nextDueNanos) {
    dueNanos.set(nextDueNanos);
  }

  public int recordAttempt() {
    return attempts.incrementAndGet();
  }

  public int attempts() {
    return attempts.get();
  }

  public TaskStatus status() {
    return status.get();
  }

  public boolean cancelled() {
    return status.get() == TaskStatus.CANCELLED;
  }

  public boolean cancel() {
    TaskStatus current = status.get();
    if (current == TaskStatus.DONE || current == TaskStatus.FAILED) {
      return false;
    }
    status.set(TaskStatus.CANCELLED);
    return true;
  }

  public void markRunning() {
    status.compareAndSet(TaskStatus.SCHEDULED, TaskStatus.RUNNING);
  }

  public void markScheduled() {
    status.compareAndSet(TaskStatus.RUNNING, TaskStatus.SCHEDULED);
  }

  public void markDone() {
    status.compareAndSet(TaskStatus.RUNNING, TaskStatus.DONE);
  }

  public void markFailed() {
    status.set(TaskStatus.FAILED);
  }

  @Override
  public long getDelay(TimeUnit unit) {
    return unit.convert(dueNanos.get() - System.nanoTime(), TimeUnit.NANOSECONDS);
  }

  @Override
  public int compareTo(Delayed other) {
    if (other == this) {
      return 0;
    }
    if (other instanceof ScheduledTask task) {
      int byTime = Long.compare(dueNanos.get(), task.dueNanos.get());
      if (byTime != 0) {
        return byTime;
      }
      int byPriority = Integer.compare(task.priority, priority);
      if (byPriority != 0) {
        return byPriority;
      }
      return Long.compare(id, task.id);
    }
    return Long.compare(getDelay(TimeUnit.NANOSECONDS), other.getDelay(TimeUnit.NANOSECONDS));
  }
}
