package com.codivora.education.scheduler.core;

import com.codivora.education.scheduler.task.ScheduledTask;
import java.util.PriorityQueue;

public final class NaiveSleepScheduler {
  private final PriorityQueue<ScheduledTask> heap = new PriorityQueue<>();
  private volatile boolean running;
  private Thread worker;

  public void start() {
    running = true;
    worker = new Thread(this::loop, "naive-sleep");
    worker.start();
  }

  public synchronized void submit(ScheduledTask task) {
    heap.add(task);
  }

  private void loop() {
    while (running) {
      ScheduledTask head;
      synchronized (this) {
        head = heap.peek();
      }
      if (head == null) {
        sleep(5L);
        continue;
      }
      long delayMs = Math.max(0L, (head.dueNanos() - System.nanoTime()) / 1_000_000L);
      sleep(delayMs);
      ScheduledTask due;
      synchronized (this) {
        due = heap.poll();
      }
      if (due != null && !due.cancelled()) {
        due.markRunning();
        due.body().run();
        due.markDone();
      }
    }
  }

  public void stop() {
    running = false;
    if (worker != null) {
      worker.interrupt();
    }
  }

  private void sleep(long millis) {
    try {
      Thread.sleep(millis);
    } catch (InterruptedException interrupted) {
      Thread.currentThread().interrupt();
    }
  }
}
