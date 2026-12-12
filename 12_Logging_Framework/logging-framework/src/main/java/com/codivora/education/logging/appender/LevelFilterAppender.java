package com.codivora.education.logging.appender;

import com.codivora.education.logging.event.LogEvent;
import com.codivora.education.logging.level.LogLevel;
import java.util.Objects;

public final class LevelFilterAppender implements Appender {
  private final LogLevel threshold;
  private final Appender delegate;

  public LevelFilterAppender(LogLevel threshold, Appender delegate) {
    this.threshold = Objects.requireNonNull(threshold, "threshold");
    this.delegate = Objects.requireNonNull(delegate, "delegate");
  }

  @Override
  public void append(LogEvent event) {
    if (threshold.allows(event.level())) {
      delegate.append(event);
    }
  }

  @Override
  public void close() {
    delegate.close();
  }
}
