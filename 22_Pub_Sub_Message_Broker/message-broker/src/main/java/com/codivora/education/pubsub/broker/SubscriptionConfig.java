package com.codivora.education.pubsub.broker;

import com.codivora.education.pubsub.backpressure.BackpressureMode;
import com.codivora.education.pubsub.domain.Message;
import java.util.function.Predicate;

public record SubscriptionConfig(
    int capacity, BackpressureMode mode, Predicate<Message> filter, int maxRetries) {
  public SubscriptionConfig {
    if (capacity <= 0) {
      throw new IllegalArgumentException("queue capacity must be positive");
    }
    if (maxRetries < 0) {
      throw new IllegalArgumentException("maxRetries must be non-negative");
    }
    if (filter == null) {
      filter = message -> true;
    }
  }

  public static SubscriptionConfig defaults() {
    return new SubscriptionConfig(1024, BackpressureMode.BLOCK_PUBLISHER, message -> true, 3);
  }

  public SubscriptionConfig withCapacity(int newCapacity) {
    return new SubscriptionConfig(newCapacity, mode, filter, maxRetries);
  }

  public SubscriptionConfig withMode(BackpressureMode newMode) {
    return new SubscriptionConfig(capacity, newMode, filter, maxRetries);
  }

  public SubscriptionConfig withFilter(Predicate<Message> newFilter) {
    return new SubscriptionConfig(capacity, mode, newFilter, maxRetries);
  }

  public SubscriptionConfig withMaxRetries(int newMaxRetries) {
    return new SubscriptionConfig(capacity, mode, filter, newMaxRetries);
  }
}
