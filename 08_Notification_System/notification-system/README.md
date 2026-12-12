# Notification System (LLD)

Runnable Spring Boot module for the Notification System deep-dive. It models the full in-process
object model and demonstrates every pattern the chapter teaches.

## What it demonstrates
- **Strategy**: `NotificationChannel` with `EmailChannel`, `SmsChannel`, `PushChannel` — the
  service calls one `send()`; the concrete engine is swappable.
- **Factory**: `ChannelRegistry` maps a `ChannelType` to a fully-wired (decorated) channel.
- **Observer**: `EventBus` — producers `publish` a `DomainEvent`; `NotificationService`
  subscribes and reacts. The emitter holds no reference to the notifier.
- **Decorator**: `RetryingChannel`, `RateLimitedChannel`, `LoggingChannel` wrap any channel.
  Ordering is rate-limit OUTSIDE retry, so a retry burst costs ONE token against the cap.
- **Builder**: `Notification.builder()` produces an immutable, thread-safe notification.
- **Chain of Responsibility**: the send pipeline is `Validation -> Template -> Preference ->
  Dedup -> Dispatch` handlers, each able to short-circuit.
- **Async + bounded queue**: `NotificationDispatcher` holds one bounded lane per `Priority`
  drained by a worker; `submit` returns immediately and rejects on overflow (backpressure).
- **Correctness**: dedup with **mark-before-send** (`DedupStore.putIfAbsent`), retry with
  exponential backoff + jitter then **dead-letter** on exhaustion, **priority lanes** (OTP
  before marketing), per-user preferences/opt-out, and template locale fallback.

## Run the trace demo (no server, self-terminating)
```
mvn -q -o compile
java -cp target/classes com.codivora.education.notification.NotificationDemo
```

## Run the REST service
```
mvn -q spring-boot:run
./curl.sh
```
Endpoints: `POST /notifications/events`, `POST /notifications/preferences`,
`GET /notifications/deliveries`, `GET /notifications/dead-letters`.

Note: the in-process queue is not durable (JVM death loses it). The distributed version swaps
the `BlockingQueue` for Kafka/SQS, workers for consumer groups, and dedup into Redis.
