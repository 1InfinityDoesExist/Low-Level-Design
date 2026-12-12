package com.codivora.education.logging.core;

import com.codivora.education.logging.event.LogEvent;
import com.codivora.education.logging.event.Mdc;
import com.codivora.education.logging.level.LogLevel;
import java.time.Instant;
import java.util.function.Supplier;

public final class Logger {
  private final String name;
  private final LoggerConfig config;

  Logger(String name, LoggerConfig config) {
    this.name = name;
    this.config = config;
  }

  public String name() {
    return name;
  }

  public LogLevel level() {
    return config.level();
  }

  public boolean isEnabled(LogLevel level) {
    return config.level().allows(level);
  }

  public void log(LogLevel level, Supplier<String> message) {
    if (!isEnabled(level)) {
      return;
    }
    LogEvent event =
        new LogEvent(
            level,
            Instant.now(),
            Thread.currentThread().getName(),
            name,
            message.get(),
            Mdc.snapshot());
    config.appenders().forEach(appender -> appender.append(event));
  }

  public void trace(String message) {
    log(LogLevel.TRACE, () -> message);
  }

  public void debug(String message) {
    log(LogLevel.DEBUG, () -> message);
  }

  public void debug(Supplier<String> message) {
    log(LogLevel.DEBUG, message);
  }

  public void info(String message) {
    log(LogLevel.INFO, () -> message);
  }

  public void info(Supplier<String> message) {
    log(LogLevel.INFO, message);
  }

  public void warn(String message) {
    log(LogLevel.WARN, () -> message);
  }

  public void error(String message) {
    log(LogLevel.ERROR, () -> message);
  }
}
