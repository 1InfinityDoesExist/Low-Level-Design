package com.codivora.education.logging;

import com.codivora.education.logging.appender.Appender;
import com.codivora.education.logging.appender.AsyncAppender;
import com.codivora.education.logging.appender.CollectingAppender;
import com.codivora.education.logging.appender.ConsoleAppender;
import com.codivora.education.logging.appender.FileAppender;
import com.codivora.education.logging.appender.LevelFilterAppender;
import com.codivora.education.logging.appender.OverflowPolicy;
import com.codivora.education.logging.chain.ConsoleHandler;
import com.codivora.education.logging.chain.EmailHandler;
import com.codivora.education.logging.chain.FileHandler;
import com.codivora.education.logging.chain.LogHandler;
import com.codivora.education.logging.core.LogManager;
import com.codivora.education.logging.core.Logger;
import com.codivora.education.logging.core.LoggerConfig;
import com.codivora.education.logging.event.LogEvent;
import com.codivora.education.logging.event.Mdc;
import com.codivora.education.logging.format.JsonLayout;
import com.codivora.education.logging.format.PatternLayout;
import com.codivora.education.logging.level.LogLevel;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;

public final class LoggingDemo {
  private LoggingDemo() {}

  public static void main(String[] args) throws IOException, InterruptedException {
    cheapEarlyExit();
    fanOutWithLayouts();
    levelRouting();
    chainOfResponsibility();
    decoratorStack();
    asyncOverflow();
    threadSafety();
    loggerHierarchy();
    mdcContext();
    singletonAndFactory();
  }

  private static void cheapEarlyExit() {
    section("1. Level early-exit: a disabled log never builds its message (lazy Supplier)");
    LogManager manager = new LogManager();
    manager.setRootConfig(
        new LoggerConfig(LogLevel.INFO, List.of(new ConsoleAppender(new PatternLayout())), true));
    Logger log = manager.getLogger("demo.perf");
    AtomicInteger builds = new AtomicInteger();
    log.debug(
        () -> {
          builds.incrementAndGet();
          return "expensive dump";
        });
    print(
        "DEBUG at an INFO logger -> Supplier ran "
            + builds.get()
            + " time(s) (early exit, no string built)");
    log.info(
        () -> {
          builds.incrementAndGet();
          return "cheap info";
        });
    print("INFO passes -> Supplier ran, total builds now " + builds.get());
  }

  private static void fanOutWithLayouts() throws IOException {
    section("2. Observer fan-out + Strategy layouts: one event, console text + file JSON");
    Path file = Files.createTempFile("codivora-log", ".json");
    FileAppender fileAppender = new FileAppender(new JsonLayout(), file);
    LogManager manager = new LogManager();
    manager.setRootConfig(
        new LoggerConfig(
            LogLevel.INFO, List.of(new ConsoleAppender(new PatternLayout()), fileAppender), true));
    Logger log = manager.getLogger("com.app.order");
    log.warn("payment gateway timeout");
    fileAppender.close();
    print("file " + file.getFileName() + " received JSON:");
    Files.readAllLines(file).forEach(line -> print("  " + line));
  }

  private static void levelRouting() {
    section("3. Level routing: which severities pass an INFO-threshold logger");
    LogManager manager = new LogManager();
    manager.setRootConfig(new LoggerConfig(LogLevel.INFO, new ArrayList<>(), true));
    Logger log = manager.getLogger("com.app");
    Arrays.stream(LogLevel.values())
        .forEach(level -> print(level + " -> " + (log.isEnabled(level) ? "PASS" : "filtered")));
  }

  private static void chainOfResponsibility() {
    section("4. Chain of Responsibility: console(INFO) -> file(DEBUG) -> email(ERROR)");
    LogHandler chain = new ConsoleHandler(LogLevel.INFO);
    chain.setNext(new FileHandler(LogLevel.DEBUG)).setNext(new EmailHandler(LogLevel.ERROR));
    print("a WARN flows the chain:");
    chain.handle(event(LogLevel.WARN, "disk at 85%"));
    print("an ERROR flows the chain:");
    chain.handle(event(LogLevel.ERROR, "database unreachable"));
    print("a DEBUG flows the chain:");
    chain.handle(event(LogLevel.DEBUG, "cache miss for key 42"));
  }

  private static void decoratorStack() {
    section("5. Decorator: LevelFilter -> Async -> sink, stacked transparently");
    CollectingAppender sink = new CollectingAppender();
    Appender stack =
        new LevelFilterAppender(LogLevel.WARN, new AsyncAppender(sink, 16, OverflowPolicy.BLOCK));
    stack.append(event(LogLevel.INFO, "routine heartbeat"));
    stack.append(event(LogLevel.ERROR, "node crashed"));
    stack.close();
    print("sink received " + sink.count() + " event(s): INFO filtered out, ERROR delivered async");
  }

  private static void asyncOverflow() {
    section("6. Async bounded queue + overflow policy (drop-oldest under a log storm)");
    CollectingAppender slow = new CollectingAppender(20);
    AsyncAppender async = new AsyncAppender(slow, 4, OverflowPolicy.DROP_OLDEST);
    IntStream.rangeClosed(1, 30).forEach(i -> async.append(event(LogLevel.INFO, "burst-" + i)));
    async.close();
    print(
        "produced 30, delivered "
            + async.deliveredCount()
            + ", dropped "
            + async.droppedCount()
            + " (bounded queue kept the most recent, never OOM)");
  }

  private static void threadSafety() throws InterruptedException {
    section("7. Thread-safety: many threads, one writer, no loss, no interleaving");
    CollectingAppender sink = new CollectingAppender();
    AsyncAppender async = new AsyncAppender(sink, 256, OverflowPolicy.BLOCK);
    int threadCount = 4;
    int perThread = 250;
    List<Thread> threads = new ArrayList<>();
    for (int t = 0; t < threadCount; t++) {
      int id = t;
      Thread thread =
          new Thread(
              () -> {
                for (int i = 0; i < perThread; i++) {
                  async.append(event(LogLevel.INFO, "t" + id + "-" + i));
                }
              });
      threads.add(thread);
      thread.start();
    }
    for (Thread thread : threads) {
      thread.join();
    }
    async.close();
    print(
        threadCount
            + " threads x "
            + perThread
            + " = "
            + (threadCount * perThread)
            + " events, delivered "
            + sink.count()
            + " (single writer serialized every line)");
  }

  private static void loggerHierarchy() {
    section("8. Logger hierarchy: effective level inherited from the nearest ancestor");
    LogManager manager = new LogManager();
    manager.setRootConfig(
        new LoggerConfig(LogLevel.INFO, List.of(new ConsoleAppender(new PatternLayout())), true));
    manager.configure("com.app.db", new LoggerConfig(LogLevel.DEBUG, new ArrayList<>(), true));
    Logger pool = manager.getLogger("com.app.db.pool");
    Logger web = manager.getLogger("com.app.web");
    print("com.app.db.pool effective level = " + pool.level() + " (from com.app.db)");
    print("com.app.web effective level     = " + web.level() + " (from root)");
    pool.debug("connection acquired");
    web.debug("rendering page");
    print("web DEBUG was filtered; db.pool DEBUG printed above");
  }

  private static void mdcContext() {
    section("9. MDC: per-thread correlation id rides along on every event");
    LogManager manager = new LogManager();
    manager.setRootConfig(
        new LoggerConfig(LogLevel.INFO, List.of(new ConsoleAppender(new PatternLayout())), true));
    Logger log = manager.getLogger("com.app.api");
    Mdc.put("cid", "req-42");
    Mdc.put("user", "alice");
    log.info("handling checkout");
    Mdc.clear();
    log.info("context cleared");
  }

  private static void singletonAndFactory() {
    section("10. Singleton (one manager) + Factory (getLogger caches by name)");
    print(
        "getInstance() == getInstance() : "
            + (LogManager.getInstance() == LogManager.getInstance()));
    LogManager manager = new LogManager();
    manager.setRootConfig(new LoggerConfig(LogLevel.INFO, new ArrayList<>(), true));
    Logger first = manager.getLogger("com.app.svc");
    Logger second = manager.getLogger("com.app.svc");
    print("getLogger('com.app.svc') cached  : " + (first == second));
  }

  private static LogEvent event(LogLevel level, String message) {
    return new LogEvent(
        level, Instant.now(), Thread.currentThread().getName(), "demo", message, Map.of());
  }

  private static void section(String title) {
    System.out.println();
    System.out.println("=== " + title + " ===");
  }

  private static void print(String line) {
    System.out.println("  " + line);
  }
}
