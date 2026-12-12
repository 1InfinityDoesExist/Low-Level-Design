package com.codivora.education.logging.appender;

import com.codivora.education.logging.event.LogEvent;
import com.codivora.education.logging.format.Formatter;
import java.util.Objects;

public final class ConsoleAppender implements Appender {
  private final Formatter formatter;
  private final String tag;

  public ConsoleAppender(Formatter formatter) {
    this(formatter, "console");
  }

  public ConsoleAppender(Formatter formatter, String tag) {
    this.formatter = Objects.requireNonNull(formatter, "formatter");
    this.tag = Objects.requireNonNull(tag, "tag");
  }

  @Override
  public synchronized void append(LogEvent event) {
    System.out.println("    [" + tag + "] " + formatter.format(event));
  }

  @Override
  public void close() {}
}
