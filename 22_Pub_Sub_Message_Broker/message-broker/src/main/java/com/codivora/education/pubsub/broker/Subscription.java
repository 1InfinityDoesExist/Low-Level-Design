package com.codivora.education.pubsub.broker;

import com.codivora.education.pubsub.backpressure.BackpressurePolicy;
import com.codivora.education.pubsub.domain.Message;
import com.codivora.education.pubsub.domain.Subscriber;
import java.util.Map;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.function.Predicate;

public final class Subscription {
  private final String id;
  private final String topic;
  private final Subscriber subscriber;
  private final BlockingQueue<Message> queue;
  private final BackpressurePolicy policy;
  private final Predicate<Message> filter;
  private final int maxRetries;
  private final Consumer<Message> deadLetterSink;
  private final Map<String, Integer> attempts = new ConcurrentHashMap<>();
  private volatile long lastAckedOffset = -1;
  private volatile boolean running = true;
  private Thread worker;

  public Subscription(
      String id,
      String topic,
      Subscriber subscriber,
      int capacity,
      BackpressurePolicy policy,
      Predicate<Message> filter,
      int maxRetries,
      Consumer<Message> deadLetterSink) {
    this.id = id;
    this.topic = topic;
    this.subscriber = subscriber;
    this.queue = new ArrayBlockingQueue<>(capacity);
    this.policy = policy;
    this.filter = filter;
    this.maxRetries = maxRetries;
    this.deadLetterSink = deadLetterSink;
  }

  public void start() {
    worker = new Thread(this::run, "sub-" + id);
    worker.setDaemon(true);
    worker.start();
  }

  public void enqueue(Message message) {
    if (!filter.test(message)) {
      return;
    }
    if (!queue.offer(message)) {
      policy.onFull(queue, message);
    }
  }

  private void run() {
    while (running) {
      Message message;
      try {
        message = queue.poll(100, TimeUnit.MILLISECONDS);
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
        return;
      }
      if (message != null) {
        deliver(message);
      }
    }
  }

  private void deliver(Message message) {
    try {
      subscriber.onMessage(message);
      lastAckedOffset = message.offset();
      attempts.remove(message.id());
    } catch (RuntimeException failure) {
      int tries = attempts.merge(message.id(), 1, Integer::sum);
      if (tries <= maxRetries) {
        enqueue(message);
        return;
      }
      attempts.remove(message.id());
      deadLetterSink.accept(message);
      lastAckedOffset = message.offset();
    }
  }

  public String id() {
    return id;
  }

  public String topic() {
    return topic;
  }

  public long lastAckedOffset() {
    return lastAckedOffset;
  }

  public int queueDepth() {
    return queue.size();
  }

  public void stop() {
    running = false;
    if (worker != null) {
      worker.interrupt();
    }
  }
}
