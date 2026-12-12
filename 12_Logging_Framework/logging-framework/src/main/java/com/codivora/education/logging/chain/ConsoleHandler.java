package com.codivora.education.logging.chain;

import com.codivora.education.logging.event.LogEvent;
import com.codivora.education.logging.level.LogLevel;

public final class ConsoleHandler extends LogHandler {
  public ConsoleHandler(LogLevel threshold) {
    super(threshold);
  }

  @Override
  protected void write(LogEvent event) {
    System.out.println("    console <- " + event.level() + " " + event.message());
  }
}
