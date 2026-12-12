package com.codivora.education.logging.core;

import com.codivora.education.logging.appender.Appender;
import com.codivora.education.logging.level.LogLevel;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class LogManager {
  private static final class Holder {
    private static final LogManager INSTANCE = new LogManager();
  }

  private final Map<String, LoggerConfig> explicit = new ConcurrentHashMap<>();
  private final Map<String, Logger> cache = new ConcurrentHashMap<>();
  private volatile LoggerConfig rootConfig =
      new LoggerConfig(LogLevel.INFO, new ArrayList<>(), true);

  public static LogManager getInstance() {
    return Holder.INSTANCE;
  }

  public void setRootConfig(LoggerConfig config) {
    this.rootConfig = config;
    cache.clear();
  }

  public void configure(String name, LoggerConfig config) {
    explicit.put(name, config);
    cache.clear();
  }

  public Logger getLogger(String name) {
    return cache.computeIfAbsent(name, key -> new Logger(key, resolve(key)));
  }

  private LoggerConfig resolve(String name) {
    LogLevel level = null;
    List<Appender> appenders = new ArrayList<>();
    boolean reachRoot = true;
    for (String ancestor : ancestors(name)) {
      LoggerConfig config = explicit.get(ancestor);
      if (config == null) {
        continue;
      }
      if (level == null) {
        level = config.level();
      }
      appenders.addAll(config.appenders());
      if (!config.additive()) {
        reachRoot = false;
        break;
      }
    }
    if (reachRoot) {
      if (level == null) {
        level = rootConfig.level();
      }
      appenders.addAll(rootConfig.appenders());
    }
    if (level == null) {
      level = rootConfig.level();
    }
    return new LoggerConfig(level, appenders, true);
  }

  private List<String> ancestors(String name) {
    List<String> chain = new ArrayList<>();
    String current = name;
    while (!current.isEmpty()) {
      chain.add(current);
      int dot = current.lastIndexOf('.');
      current = dot < 0 ? "" : current.substring(0, dot);
    }
    return chain;
  }

  public void shutdown() {
    Set<Appender> distinct = java.util.Collections.newSetFromMap(new IdentityHashMap<>());
    distinct.addAll(rootConfig.appenders());
    explicit.values().forEach(config -> distinct.addAll(config.appenders()));
    distinct.forEach(Appender::close);
  }
}
