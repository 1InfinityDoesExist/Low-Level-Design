package com.codivora.education.logging.chain;

import com.codivora.education.logging.event.LogEvent;
import com.codivora.education.logging.level.LogLevel;

public final class EmailHandler extends LogHandler {
  public EmailHandler(LogLevel threshold) {
    super(threshold);
  }

  @Override
  protected void write(LogEvent event) {
    System.out.println("    email   <- " + event.level() + " " + event.message() + " (paged!)");
  }
}
