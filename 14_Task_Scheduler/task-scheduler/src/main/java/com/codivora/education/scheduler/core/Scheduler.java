package com.codivora.education.scheduler.core;

import com.codivora.education.scheduler.policy.NextRunPolicy;
import com.codivora.education.scheduler.task.ScheduledTask;
import com.codivora.education.scheduler.task.TaskFactory;
import java.time.Duration;
import java.util.PriorityQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Consumer;

public final class Scheduler {
  private final PriorityQueue<ScheduledTask> heap = new PriorityQueue<>();
  private final ReentrantLock lock = new ReentrantLock();
  private final Condition earlierTask = lock.newCondition();
  private final ExecutorService workers;
  private final Clock clock;
  private final Consumer<ScheduledTask> deadLetter;
  private volatile boolean running;
  private Thread dispatcher;

  public Scheduler(ExecutorService workers, Clock clock, Consumer<ScheduledTask> deadLetter) {
    this.workers = workers;
    this.clock = clock;
    this.deadLetter = deadLetter;
  }

  public static Scheduler withWorkers(int poolSize, Consumer<ScheduledTask> deadLetter) {
    return new Scheduler(Executors.newFixedThreadPool(poolSize), Clock.MONOTONIC, deadLetter);
  }

  public void start() {
    running = true;
    dispatcher = new Thread(this::dispatchLoop, "scheduler-dispatcher");
    dispatcher.start();
  }

  public long now() {
    return clock.nanos();
  }

  public TaskHandle scheduleAt(String name, Runnable body, long dueNanos, int priority) {
    return submit(TaskFactory.oneOff(name, body, dueNanos, priority));
  }

  public TaskHandle scheduleAfter(String name, Runnable body, Duration delay) {
    return submit(TaskFactory.oneOff(name, body, clock.nanos() + delay.toNanos()));
  }

  public TaskHandle scheduleRetryable(
      String name, Runnable body, Duration delay, int maxAttempts, Duration backoff) {
    return submit(
        TaskFactory.retryable(name, body, clock.nanos() + delay.toNanos(), maxAttempts, backoff));
  }

  public TaskHandle scheduleRecurring(
      String name, Runnable body, Duration firstDelay, Duration period, NextRunPolicy policy) {
    return submit(
        TaskFactory.recurring(name, body, clock.nanos() + firstDelay.toNanos(), period, policy));
  }

  public TaskHandle submit(ScheduledTask task) {
    enqueue(task);
    return new TaskHandle(task, this);
  }

  boolean cancel(ScheduledTask task) {
    lock.lock();
    try {
      boolean cancelled = task.cancel();
      heap.remove(task);
      earlierTask.signal();
      return cancelled;
    } finally {
      lock.unlock();
    }
  }

  private void enqueue(ScheduledTask task) {
    lock.lock();
    try {
      heap.add(task);
      if (heap.peek() == task) {
        earlierTask.signal();
      }
    } finally {
      lock.unlock();
    }
  }

  private void dispatchLoop() {
    lock.lock();
    try {
      while (running) {
        if (heap.isEmpty()) {
          earlierTask.await();
          continue;
        }
        ScheduledTask head = heap.peek();
        long waitNanos = head.dueNanos() - clock.nanos();
        if (waitNanos <= 0) {
          heap.poll();
          if (!head.cancelled()) {
            workers.submit(() -> runBody(head));
          }
        } else {
          earlierTask.awaitNanos(waitNanos);
        }
      }
    } catch (InterruptedException interrupted) {
      Thread.currentThread().interrupt();
    } finally {
      lock.unlock();
    }
  }

  private void runBody(ScheduledTask task) {
    if (task.cancelled()) {
      return;
    }
    task.markRunning();
    try {
      task.body().run();
      onSuccess(task);
    } catch (RuntimeException failure) {
      onFailure(task);
    }
  }

  private void onSuccess(ScheduledTask task) {
    if (task.recurring() && running && !task.cancelled()) {
      long next = task.policy().nextRunNanos(task.dueNanos(), clock.nanos(), task.period());
      task.reArmTo(next);
      task.markScheduled();
      enqueue(task);
    } else {
      task.markDone();
    }
  }

  private void onFailure(ScheduledTask task) {
    int used = task.recordAttempt();
    if (used < task.maxAttempts() && running) {
      long backoff = task.retryBackoff().toNanos() * used;
      task.reArmTo(clock.nanos() + backoff);
      task.markScheduled();
      enqueue(task);
    } else {
      task.markFailed();
      deadLetter.accept(task);
    }
  }

  public void shutdown() {
    running = false;
    lock.lock();
    try {
      earlierTask.signalAll();
    } finally {
      lock.unlock();
    }
    if (dispatcher != null) {
      dispatcher.interrupt();
    }
    workers.shutdown();
    try {
      workers.awaitTermination(2, TimeUnit.SECONDS);
    } catch (InterruptedException interrupted) {
      Thread.currentThread().interrupt();
    }
  }
}
