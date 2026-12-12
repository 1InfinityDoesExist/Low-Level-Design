package com.codivora.education.logging.core;

import com.codivora.education.logging.appender.Appender;
import com.codivora.education.logging.level.LogLevel;
import java.util.ArrayList;
import java.util.List;

public final class LoggerConfig {
  private final LogLevel level;
  private final List<Appender> appenders;
  private final boolean additive;

  public LoggerConfig(LogLevel level, List<Appender> appenders, boolean additive) {
    this.level = level;
    this.appenders = new ArrayList<>(appenders);
    this.additive = additive;
  }

  public LogLevel level() {
    return level;
  }

  public List<Appender> appenders() {
    return appenders;
  }

  public boolean additive() {
    return additive;
  }
}
