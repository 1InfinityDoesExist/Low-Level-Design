package com.codivora.education.pubsub.broker;

import com.codivora.education.pubsub.backpressure.BackpressureMode;
import com.codivora.education.pubsub.backpressure.BackpressurePolicy;
import com.codivora.education.pubsub.backpressure.BlockPublisherPolicy;
import com.codivora.education.pubsub.backpressure.DeadLetterPolicy;
import com.codivora.education.pubsub.backpressure.DropNewPolicy;
import com.codivora.education.pubsub.backpressure.DropOldestPolicy;
import com.codivora.education.pubsub.domain.Message;
import com.codivora.education.pubsub.domain.Subscriber;
import java.util.EnumMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;
import java.util.function.Function;

public final class Broker {
  public static final String DEAD_LETTER_TOPIC = "__dead_letter__";

  private static final Map<BackpressureMode, Function<Consumer<Message>, BackpressurePolicy>>
      policyFactories = new EnumMap<>(BackpressureMode.class);

  static {
    policyFactories.put(BackpressureMode.BLOCK_PUBLISHER, sink -> new BlockPublisherPolicy());
    policyFactories.put(BackpressureMode.DROP_OLDEST, sink -> new DropOldestPolicy());
    policyFactories.put(BackpressureMode.DROP_NEW, sink -> new DropNewPolicy());
    policyFactories.put(BackpressureMode.TO_DLQ, DeadLetterPolicy::new);
  }

  private final Map<String, Topic> topics = new ConcurrentHashMap<>();
  private final Map<String, Subscription> subscriptions = new ConcurrentHashMap<>();
  private final AtomicLong sequence = new AtomicLong();
  private final Topic deadLetterTopic;

  public Broker() {
    this.deadLetterTopic = topics.computeIfAbsent(DEAD_LETTER_TOPIC, Topic::new);
  }

  public Topic createTopic(String name) {
    return topics.computeIfAbsent(name, Topic::new);
  }

  public Message publish(String topicName, String payload) {
    return topics.computeIfAbsent(topicName, Topic::new).publish(payload);
  }

  public String subscribe(String topicName, Subscriber subscriber) {
    return subscribe(topicName, subscriber, SubscriptionConfig.defaults());
  }

  public String subscribe(String topicName, Subscriber subscriber, SubscriptionConfig config) {
    Topic topic = topics.computeIfAbsent(topicName, Topic::new);
    String subId = "sub-" + sequence.incrementAndGet();
    Consumer<Message> deadLetterSink =
        message ->
            deadLetterTopic.publish(
                "dlq[" + topicName + "#" + message.offset() + "] " + message.payload());
    BackpressurePolicy policy = resolvePolicy(config.mode(), deadLetterSink);
    Subscription subscription =
        new Subscription(
            subId,
            topicName,
            subscriber,
            config.capacity(),
            policy,
            config.filter(),
            config.maxRetries(),
            deadLetterSink);
    topic.addSubscription(subscription);
    subscriptions.put(subId, subscription);
    subscription.start();
    return subId;
  }

  public void unsubscribe(String topicName, String subId) {
    Topic topic = topics.get(topicName);
    if (topic != null) {
      Subscription removed = topic.removeSubscription(subId);
      if (removed != null) {
        removed.stop();
      }
    }
    subscriptions.remove(subId);
  }

  public void replay(String topicName, String subId, long fromOffset) {
    requireTopic(topicName).replay(subId, fromOffset);
  }

  public Topic topic(String topicName) {
    return requireTopic(topicName);
  }

  public Topic deadLetterTopic() {
    return deadLetterTopic;
  }

  public void shutdown() {
    subscriptions.values().forEach(Subscription::stop);
  }

  private Topic requireTopic(String topicName) {
    Topic topic = topics.get(topicName);
    if (topic == null) {
      throw new IllegalArgumentException("unknown topic " + topicName);
    }
    return topic;
  }

  private BackpressurePolicy resolvePolicy(
      BackpressureMode mode, Consumer<Message> deadLetterSink) {
    return policyFactories.get(mode).apply(deadLetterSink);
  }
}
