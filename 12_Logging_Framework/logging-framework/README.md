# Logging Framework (LLD)

Runnable module for the Logging Framework deep-dive — Logback/SLF4J's object model in
miniature. It composes the pattern trio plus a Chain of Responsibility, an async
Decorator, and a logger hierarchy.

## What it demonstrates
- **LogLevel** enum (`TRACE<DEBUG<INFO<WARN<ERROR`) with an `allows` threshold check.
- **Cheap early exit**: `Logger.log(level, Supplier)` rejects below-threshold calls before
  the message string is ever built (the number-one logging perf fix; SLF4J placeholders).
- **Observer**: a `Logger` fans one `LogEvent` out to many `Appender`s
  (`ConsoleAppender`, `FileAppender` writing real JSON to a temp file).
- **Strategy**: `Formatter` layouts — `PatternLayout` (human text) and `JsonLayout`.
- **Chain of Responsibility**: `LogHandler` chain `console(INFO) -> file(DEBUG) ->
  email(ERROR)`; each link handles-or-passes on one integer compare.
- **Decorator**: `AsyncAppender` (bounded queue + single writer thread + explicit
  `OverflowPolicy` DROP_OLDEST / BLOCK, flush on `close`) and `LevelFilterAppender` wrap
  any appender transparently and stack.
- **Thread-safety**: the async single-writer serialises every line (1000 events from 4
  threads, no loss, no interleaving).
- **Singleton + Factory**: `LogManager` (holder-idiom singleton) caches loggers by name
  and resolves the **logger hierarchy** (effective level inherited from the nearest
  ancestor: `com.app.db=DEBUG`, root `INFO`).
- **MDC**: a per-thread correlation id captured into every event.

## Run the trace demo (no server, self-terminating)
```
mvn -q -o compile
java -cp target/classes com.codivora.education.logging.LoggingDemo
```
