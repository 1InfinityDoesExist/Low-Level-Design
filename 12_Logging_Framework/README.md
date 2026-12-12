# Logging Framework — Spring Boot examples

Aggregator for the Logging Framework LLD chapter.

## Modules
- `logging-framework` — a Logback-style logger: LogLevel threshold with cheap early exit,
  Observer appender fan-out, Strategy layouts (pattern/JSON), a Chain-of-Responsibility
  level chain, a Decorator `AsyncAppender` (bounded queue + overflow policy), the
  Singleton+Factory `LogManager` with logger-hierarchy inheritance, and MDC. Runnable
  trace via `LoggingDemo`.

## Build
```
mvn -q -o compile
```
