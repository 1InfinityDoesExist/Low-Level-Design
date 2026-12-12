package com.codivora.education.logging.format;

import com.codivora.education.logging.event.LogEvent;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

public final class PatternLayout implements Formatter {
  @Override
  public String format(LogEvent event) {
    String timestamp =
        DateTimeFormatter.ISO_INSTANT.format(event.timestamp().truncatedTo(ChronoUnit.MILLIS));
    String context = event.context().isEmpty() ? "" : " " + event.context();
    return timestamp
        + " ["
        + event.threadName()
        + "] "
        + String.format("%-5s", event.level())
        + " "
        + event.loggerName()
        + " - "
        + event.message()
        + context;
  }
}
