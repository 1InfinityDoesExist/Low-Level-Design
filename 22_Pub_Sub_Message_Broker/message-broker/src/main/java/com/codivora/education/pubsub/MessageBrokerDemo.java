package com.codivora.education.pubsub;

import com.codivora.education.pubsub.backpressure.BackpressurePolicy;
import com.codivora.education.pubsub.backpressure.BlockPublisherPolicy;
import com.codivora.education.pubsub.backpressure.DeadLetterPolicy;
import com.codivora.education.pubsub.backpressure.DropNewPolicy;
import com.codivora.education.pubsub.backpressure.DropOldestPolicy;
import com.codivora.education.pubsub.broker.Broker;
import com.codivora.education.pubsub.broker.SubscriptionConfig;
import com.codivora.education.pubsub.domain.Message;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BooleanSupplier;

public final class MessageBrokerDemo {
  private MessageBrokerDemo() {}

  public static void main(String[] args) throws InterruptedException {
    fanoutIsolationDrill();
    replayDrill();
    atLeastOnceDrill();
    deadLetterDrill();
    backpressureDrill();
    concurrencyRaceDrill();
    filterDrill();
    lateSubscriberDrill();
    shutdownDrill();
  }

  private static void fanoutIsolationDrill() {
    section("1. Fanout + Observer: one slow subscriber never blocks publisher or the others");
    Broker broker = new Broker();
    AtomicInteger email = new AtomicInteger();
    AtomicInteger warehouse = new AtomicInteger();
    AtomicInteger analytics = new AtomicInteger();
    broker.subscribe("orders", message -> email.incrementAndGet());
    broker.subscribe("orders", message -> warehouse.incrementAndGet());
    broker.subscribe(
        "orders",
        message -> {
          sleep(120);
          analytics.incrementAndGet();
        });
    long startNanos = System.nanoTime();
    for (int i = 1; i <= 5; i++) {
      broker.publish("orders", "order#" + i);
    }
    long publishMicros = (System.nanoTime() - startNanos) / 1000;
    awaitUntil(() -> email.get() == 5 && warehouse.get() == 5, 2000);
    print("publish of 5 returned in " + publishMicros + " us (publisher never runs handlers)");
    print("fast Email delivered = " + email.get() + ", Warehouse = " + warehouse.get());
    print("slow Analytics processed so far = " + analytics.get() + " (its own queue lags)");
    awaitUntil(() -> analytics.get() == 5, 3000);
    print("after drain, Analytics delivered = " + analytics.get() + " (isolated, none lost)");
    broker.shutdown();
  }

  private static void replayDrill() {
    section("2. Per-subscriber offset + replay: the append-only log lets a cursor rewind");
    Broker broker = new Broker();
    List<String> received = Collections.synchronizedList(new ArrayList<>());
    String subId = broker.subscribe("news", message -> received.add(message.payload()));
    broker.publish("news", "headline-0");
    broker.publish("news", "headline-1");
    broker.publish("news", "headline-2");
    awaitUntil(() -> received.size() == 3, 2000);
    print("delivered live = " + received);
    broker.replay("news", subId, 1);
    awaitUntil(() -> received.size() == 5, 2000);
    print("after replay(from offset 1) = " + received);
    print("topic log retained size = " + broker.topic("news").size());
    broker.shutdown();
  }

  private static void atLeastOnceDrill() {
    section("3. At-least-once: ack-after + redelivery; idempotent handler counts once");
    Broker broker = new Broker();
    AtomicInteger deliveries = new AtomicInteger();
    AtomicInteger effects = new AtomicInteger();
    Set<String> failedOnce = ConcurrentHashMap.newKeySet();
    Set<String> processed = ConcurrentHashMap.newKeySet();
    broker.subscribe(
        "payments",
        message -> {
          deliveries.incrementAndGet();
          if (message.payload().contains("flaky") && failedOnce.add(message.id())) {
            throw new IllegalStateException("transient failure, will be redelivered");
          }
          if (processed.add(message.id())) {
            effects.incrementAndGet();
          }
        });
    broker.publish("payments", "charge-1");
    broker.publish("payments", "flaky charge-2");
    awaitUntil(() -> effects.get() == 2, 2000);
    print("deliveries incl. redelivery = " + deliveries.get() + " (flaky message arrived twice)");
    print("committed effects = " + effects.get() + " (idempotency key made the retry a no-op)");
    broker.shutdown();
  }

  private static void deadLetterDrill() {
    section("4. Poison message: retried maxRetries times, then routed to the dead-letter topic");
    Broker broker = new Broker();
    List<String> deadLettered = Collections.synchronizedList(new ArrayList<>());
    broker.subscribe(Broker.DEAD_LETTER_TOPIC, message -> deadLettered.add(message.payload()));
    AtomicInteger attempts = new AtomicInteger();
    broker.subscribe(
        "jobs",
        message -> {
          attempts.incrementAndGet();
          throw new IllegalStateException("always fails");
        },
        SubscriptionConfig.defaults().withMaxRetries(2));
    broker.publish("jobs", "poison-1");
    awaitUntil(() -> !deadLettered.isEmpty(), 2000);
    print("delivery attempts before giving up = " + attempts.get() + " (1 original + 2 retries)");
    print("dead-letter topic received = " + deadLettered);
    broker.shutdown();
  }

  private static void backpressureDrill() throws InterruptedException {
    section("5. Backpressure Strategy: four named policies for a full bounded queue");
    Message m0 = msg("m0", 0);
    Message m1 = msg("m1", 1);
    Message m2 = msg("m2", 2);

    BlockingQueue<Message> dropOldest = full(m0, m1);
    new DropOldestPolicy().onFull(dropOldest, m2);
    print("DROP_OLDEST -> " + payloads(dropOldest) + " (evicted head, kept newest)");

    BlockingQueue<Message> dropNew = full(m0, m1);
    boolean acceptedNew = new DropNewPolicy().onFull(dropNew, m2);
    print("DROP_NEW    -> " + payloads(dropNew) + " (rejected m2, accepted=" + acceptedNew + ")");

    BlockingQueue<Message> toDlq = full(m0, m1);
    List<String> dlq = new ArrayList<>();
    new DeadLetterPolicy(message -> dlq.add(message.payload())).onFull(toDlq, m2);
    print("TO_DLQ      -> queue " + payloads(toDlq) + ", dlq " + dlq);

    BlockingQueue<Message> blocking = full(m0, m1);
    BackpressurePolicy block = new BlockPublisherPolicy();
    Thread publisher = new Thread(() -> block.onFull(blocking, m2));
    publisher.start();
    sleep(50);
    Message freed = blocking.poll();
    publisher.join(1000);
    print(
        "BLOCK_PUB   -> waited, drained "
            + freed.payload()
            + ", then "
            + payloads(blocking)
            + " (lossless)");
  }

  private static void concurrencyRaceDrill() throws InterruptedException {
    section("6. Concurrency corner: publish races subscribe/unsubscribe, no CME");
    Broker broker = new Broker();
    broker.createTopic("race");
    AtomicInteger delivered = new AtomicInteger();
    AtomicInteger errors = new AtomicInteger();
    broker.subscribe("race", message -> delivered.incrementAndGet());
    Thread.UncaughtExceptionHandler handler = (thread, error) -> errors.incrementAndGet();

    Thread churner =
        new Thread(
            () -> {
              for (int i = 0; i < 300; i++) {
                String id = broker.subscribe("race", message -> {});
                broker.unsubscribe("race", id);
              }
            });
    Thread publisher =
        new Thread(
            () -> {
              for (int i = 0; i < 500; i++) {
                broker.publish("race", "event-" + i);
              }
            });
    churner.setUncaughtExceptionHandler(handler);
    publisher.setUncaughtExceptionHandler(handler);
    churner.start();
    publisher.start();
    churner.join();
    publisher.join();
    print(
        "published 500 while subscribers churned; ConcurrentModificationExceptions = "
            + errors.get());
    print(
        "stable subscriber delivered at least " + delivered.get() + " of 500 (weakly consistent)");
    broker.shutdown();
  }

  private static void filterDrill() {
    section("7. Filter predicate: only matching messages are enqueued (drop at fanout)");
    Broker broker = new Broker();
    AtomicInteger urgent = new AtomicInteger();
    broker.subscribe(
        "alerts",
        message -> urgent.incrementAndGet(),
        SubscriptionConfig.defaults()
            .withFilter(message -> message.payload().startsWith("URGENT")));
    broker.publish("alerts", "URGENT fire on floor 3");
    broker.publish("alerts", "info coffee is ready");
    broker.publish("alerts", "URGENT flood in basement");
    awaitUntil(() -> urgent.get() == 2, 2000);
    print("filtered subscriber received " + urgent.get() + " of 3 published (info dropped)");
    broker.shutdown();
  }

  private static void lateSubscriberDrill() {
    section("8. Zero subscribers + late join: log still appends, late subscriber replays");
    Broker broker = new Broker();
    broker.publish("audit", "a0");
    broker.publish("audit", "a1");
    print("published to 0 subscribers; retained log size = " + broker.topic("audit").size());
    List<String> late = Collections.synchronizedList(new ArrayList<>());
    String subId = broker.subscribe("audit", message -> late.add(message.payload()));
    broker.replay("audit", subId, 0);
    awaitUntil(() -> late.size() == 2, 2000);
    print("late subscriber replayed from offset 0 = " + late);
    broker.shutdown();
  }

  private static void shutdownDrill() {
    section("9. Graceful shutdown: stop accepting, drain, stop workers");
    Broker broker = new Broker();
    AtomicInteger delivered = new AtomicInteger();
    broker.subscribe("tasks", message -> delivered.incrementAndGet());
    broker.publish("tasks", "t0");
    broker.publish("tasks", "t1");
    broker.publish("tasks", "t2");
    awaitUntil(() -> delivered.get() == 3, 2000);
    broker.shutdown();
    print("broker shut down; delivered before stop = " + delivered.get() + ", workers stopped");
  }

  private static BlockingQueue<Message> full(Message first, Message second) {
    BlockingQueue<Message> queue = new ArrayBlockingQueue<>(2);
    queue.offer(first);
    queue.offer(second);
    return queue;
  }

  private static List<String> payloads(BlockingQueue<Message> queue) {
    return queue.stream().map(Message::payload).toList();
  }

  private static Message msg(String payload, long offset) {
    return new Message(payload, payload, Instant.now(), offset);
  }

  private static void awaitUntil(BooleanSupplier condition, long timeoutMillis) {
    long deadline = System.currentTimeMillis() + timeoutMillis;
    while (System.currentTimeMillis() < deadline) {
      if (condition.getAsBoolean()) {
        return;
      }
      sleep(5);
    }
  }

  private static void sleep(long millis) {
    try {
      Thread.sleep(millis);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
  }

  private static void section(String title) {
    System.out.println();
    System.out.println("=== " + title + " ===");
  }

  private static void print(String line) {
    System.out.println("  " + line);
  }
}
