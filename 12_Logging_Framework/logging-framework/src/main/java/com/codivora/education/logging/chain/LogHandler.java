package com.codivora.education.logging.chain;

import com.codivora.education.logging.event.LogEvent;
import com.codivora.education.logging.level.LogLevel;
import java.util.Objects;

public abstract class LogHandler {
  private final LogLevel threshold;
  private LogHandler next;

  protected LogHandler(LogLevel threshold) {
    this.threshold = Objects.requireNonNull(threshold, "threshold");
  }

  public LogHandler setNext(LogHandler next) {
    this.next = next;
    return next;
  }

  public void handle(LogEvent event) {
    if (threshold.allows(event.level())) {
      write(event);
    }
    if (next != null) {
      next.handle(event);
    }
  }

  protected abstract void write(LogEvent event);
}
