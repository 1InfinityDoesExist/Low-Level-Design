package com.codivora.education.logging.chain;

import com.codivora.education.logging.event.LogEvent;
import com.codivora.education.logging.level.LogLevel;

public final class FileHandler extends LogHandler {
  public FileHandler(LogLevel threshold) {
    super(threshold);
  }

  @Override
  protected void write(LogEvent event) {
    System.out.println("    file    <- " + event.level() + " " + event.message());
  }
}
