package com.codivora.education.logging.event;

import com.codivora.education.logging.level.LogLevel;
import java.time.Instant;
import java.util.Map;

public record LogEvent(
    LogLevel level,
    Instant timestamp,
    String threadName,
    String loggerName,
    String message,
    Map<String, String> context) {
  public LogEvent {
    context = Map.copyOf(context);
  }
}
