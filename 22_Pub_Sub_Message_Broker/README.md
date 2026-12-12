# Pub-Sub Message Broker — Spring Boot Examples

Aggregator for the pub-sub broker LLD. One module:

- **message-broker** — Observer fanout to per-subscriber bounded queues, append-only log +
  offsets for replay, at-least-once redelivery with a dead-letter topic, swappable
  backpressure policies, and a thread-safe publish/subscribe registry.

```
mvn -q -o compile
java -cp message-broker/target/classes com.codivora.education.pubsub.MessageBrokerDemo
```
