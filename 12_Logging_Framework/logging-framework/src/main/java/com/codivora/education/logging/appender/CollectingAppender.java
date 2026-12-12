package com.codivora.education.logging.appender;

import com.codivora.education.logging.event.LogEvent;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public final class CollectingAppender implements Appender {
  private final List<LogEvent> events = new CopyOnWriteArrayList<>();
  private final long delayMillis;

  public CollectingAppender() {
    this(0L);
  }

  public CollectingAppender(long delayMillis) {
    this.delayMillis = delayMillis;
  }

  @Override
  public void append(LogEvent event) {
    if (delayMillis > 0) {
      sleep();
    }
    events.add(event);
  }

  private void sleep() {
    try {
      Thread.sleep(delayMillis);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
  }

  public List<LogEvent> events() {
    return List.copyOf(events);
  }

  public int count() {
    return events.size();
  }

  @Override
  public void close() {}
}
