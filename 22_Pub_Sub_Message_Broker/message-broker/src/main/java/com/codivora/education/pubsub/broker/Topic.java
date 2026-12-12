package com.codivora.education.pubsub.broker;

import com.codivora.education.pubsub.domain.Message;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class Topic {
  private final String name;
  private final List<Message> log = new ArrayList<>();
  private final Map<String, Subscription> subscriptions = new ConcurrentHashMap<>();

  public Topic(String name) {
    this.name = name;
  }

  public String name() {
    return name;
  }

  public Message publish(String payload) {
    Message message;
    synchronized (this) {
      long offset = log.size();
      message =
          new Message(UUID.randomUUID().toString().substring(0, 8), payload, Instant.now(), offset);
      log.add(message);
    }
    fanout(message);
    return message;
  }

  public void addSubscription(Subscription subscription) {
    subscriptions.put(subscription.id(), subscription);
  }

  public Subscription removeSubscription(String subscriptionId) {
    return subscriptions.remove(subscriptionId);
  }

  public void replay(String subscriptionId, long fromOffset) {
    Subscription subscription = subscriptions.get(subscriptionId);
    if (subscription == null) {
      throw new IllegalArgumentException("no subscription " + subscriptionId + " on " + name);
    }
    logFrom(fromOffset).forEach(subscription::enqueue);
  }

  public List<Message> logFrom(long fromOffset) {
    synchronized (this) {
      return log.stream().filter(message -> message.offset() >= fromOffset).toList();
    }
  }

  public int size() {
    synchronized (this) {
      return log.size();
    }
  }

  public int subscriberCount() {
    return subscriptions.size();
  }

  private void fanout(Message message) {
    subscriptions.values().forEach(subscription -> subscription.enqueue(message));
  }
}
