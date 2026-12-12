# Pub-Sub Message Broker (LLD)

Runnable Spring Boot module for the in-process pub-sub broker deep-dive: Kafka's skeleton
in one JVM. The load-bearing decision is **one bounded queue per subscriber**, so a slow
consumer never blocks a fast one.

## What it demonstrates
- **Observer fanout**: `Broker` (facade) -> `Topic` (append-only log) -> fans each message
  into every `Subscription`'s own queue. The publisher thread only appends and offers; it
  **never runs handler code**, which is what isolates subscribers.
- **Producer-consumer per subscriber**: each `Subscription` owns a bounded
  `ArrayBlockingQueue` and a worker thread (`take` -> `onMessage` -> ack).
- **Per-subscriber offset + replay**: the append-only log is the source of truth;
  `Broker.replay(topic, subId, fromOffset)` re-enqueues from any offset (rewind a cursor).
- **Delivery semantics**: ack-after-processing + redelivery = **at-least-once**; an
  idempotency key in the handler turns it into exactly-once *effect*.
- **Poison message -> DLQ**: after `maxRetries` redeliveries a message is routed to the
  dead-letter topic (which is just another `Topic`).
- **Backpressure Strategy**: `BackpressurePolicy` with four named policies
  (`BLOCK_PUBLISHER`, `DROP_OLDEST`, `DROP_NEW`, `TO_DLQ`) for a full bounded queue.
- **Concurrency corner**: publish races subscribe/unsubscribe over a
  `ConcurrentHashMap<subId, Subscription>` — weakly-consistent iteration, no
  `ConcurrentModificationException`.
- **Filter predicate**: a subscription can drop non-matching messages at fanout.
- **Graceful shutdown**: workers are daemon threads stopped via `Broker.shutdown()`.

## Patterns
Observer (who), Producer-Consumer (when), Strategy (backpressure failure), Facade
(`Broker`), Singleton (one broker = one registry).

## Run the trace demo (no server, self-terminating)
```
mvn -q -o compile
java -cp message-broker/target/classes com.codivora.education.pubsub.MessageBrokerDemo
```
Nine drills: fanout isolation, replay, at-least-once, dead-letter, the four backpressure
policies, the publish/unsubscribe race, filtering, late-subscriber replay, and shutdown.

## Kafka bridge
Topic log = partition log; `lastAckedOffset` = committed consumer offset; DLQ = dead-letter
topic; filter/partitions-lite = the scale-out seams. Kafka adds replication, persistence,
and consumer-group rebalancing.
