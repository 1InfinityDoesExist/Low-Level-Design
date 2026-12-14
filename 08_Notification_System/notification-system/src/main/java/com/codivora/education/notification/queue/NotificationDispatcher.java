package com.codivora.education.notification.queue;

import com.codivora.education.notification.domain.DeliveryStatus;
import com.codivora.education.notification.domain.Priority;
import com.codivora.education.notification.domain.SendResult;
import com.codivora.education.notification.factory.ChannelRegistry;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public final class NotificationDispatcher {
  private final Map<Priority, BlockingQueue<SendTask>> lanes = new EnumMap<>(Priority.class);
  private final ChannelRegistry registry;
  private final DeadLetterQueue deadLetters;
  private final DeliveryTracker tracker;
  private final ExecutorService worker;
  private final AtomicInteger submitted = new AtomicInteger();
  private final AtomicInteger processed = new AtomicInteger();
  private volatile boolean running;

  public NotificationDispatcher(
      ChannelRegistry registry,
      DeadLetterQueue deadLetters,
      DeliveryTracker tracker,
      int laneCapacity) {
    this.registry = registry;
    this.deadLetters = deadLetters;
    this.tracker = tracker;
    Arrays.stream(Priority.values())
        .forEach(priority -> lanes.put(priority, new ArrayBlockingQueue<>(laneCapacity)));
    this.worker =
        Executors.newSingleThreadExecutor(
            runnable -> {
              Thread thread = new Thread(runnable, "notification-worker");
              thread.setDaemon(true);
              return thread;
            });
  }

  public boolean submit(SendTask task) {
    boolean accepted = lanes.get(task.priority()).offer(task);
    if (accepted) {
      submitted.incrementAndGet();
    }
    return accepted;
  }

  public void start() {
    running = true;
    worker.submit(this::loop);
  }

  private void loop() {
    while (running) {
      SendTask task = pollHighestPriority();
      if (task == null) {
        sleepQuietly();
        continue;
      }
      process(task);
    }
  }

  private SendTask pollHighestPriority() {
    return Arrays.stream(Priority.values())
        .map(priority -> lanes.get(priority).poll())
        .filter(Objects::nonNull)
        .findFirst()
        .orElse(null);
  }

  private void process(SendTask task) {
    try {
      SendResult result = registry.get(task.channel()).send(task.notification(), task.message());
      tracker.record(result);
      if (result.status() == DeliveryStatus.DEAD_LETTERED) {
        deadLetters.add(task, result);
      }
    } finally {
      processed.incrementAndGet();
    }
  }

  public List<SendResult> awaitIdle() {
    while (processed.get() < submitted.get()) {
      sleepQuietly();
    }
    return new ArrayList<>(tracker.results());
  }

  public void stop() {
    running = false;
    worker.shutdownNow();
    try {
      worker.awaitTermination(1, TimeUnit.SECONDS);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
  }

  public int workerThreads() {
    return 1;
  }

  private void sleepQuietly() {
    try {
      Thread.sleep(1L);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
  }
}
