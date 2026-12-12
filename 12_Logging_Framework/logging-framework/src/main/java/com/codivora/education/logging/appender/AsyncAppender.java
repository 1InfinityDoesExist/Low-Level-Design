package com.codivora.education.logging.appender;

import com.codivora.education.logging.event.LogEvent;
import java.util.Objects;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public final class AsyncAppender implements Appender {
  private final Appender delegate;
  private final OverflowPolicy overflowPolicy;
  private final BlockingQueue<LogEvent> queue;
  private final Thread worker;
  private final AtomicLong dropped = new AtomicLong();
  private final AtomicInteger delivered = new AtomicInteger();
  private volatile boolean running = true;
  private boolean closed;

  public AsyncAppender(Appender delegate, int capacity, OverflowPolicy overflowPolicy) {
    this.delegate = Objects.requireNonNull(delegate, "delegate");
    this.overflowPolicy = Objects.requireNonNull(overflowPolicy, "overflowPolicy");
    if (capacity < 1) {
      throw new IllegalArgumentException("capacity must be positive");
    }
    this.queue = new ArrayBlockingQueue<>(capacity);
    this.worker = new Thread(this::drainLoop, "async-log-writer");
    this.worker.setDaemon(true);
    this.worker.start();
  }

  @Override
  public void append(LogEvent event) {
    if (!running) {
      return;
    }
    if (overflowPolicy == OverflowPolicy.BLOCK) {
      enqueueBlocking(event);
      return;
    }
    if (!queue.offer(event)) {
      queue.poll();
      dropped.incrementAndGet();
      queue.offer(event);
    }
  }

  private void enqueueBlocking(LogEvent event) {
    try {
      queue.put(event);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
  }

  private void drainLoop() {
    while (running || !queue.isEmpty()) {
      try {
        LogEvent event = queue.poll(50, TimeUnit.MILLISECONDS);
        if (event != null) {
          delegate.append(event);
          delivered.incrementAndGet();
        }
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
        return;
      }
    }
  }

  public long droppedCount() {
    return dropped.get();
  }

  public int deliveredCount() {
    return delivered.get();
  }

  @Override
  public void close() {
    if (closed) {
      return;
    }
    closed = true;
    running = false;
    try {
      worker.join(2000);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
    delegate.close();
  }
}
