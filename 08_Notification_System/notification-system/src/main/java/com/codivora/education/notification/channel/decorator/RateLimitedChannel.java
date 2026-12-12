package com.codivora.education.notification.channel.decorator;

import com.codivora.education.notification.channel.NotificationChannel;
import com.codivora.education.notification.domain.ChannelType;
import com.codivora.education.notification.domain.Message;
import com.codivora.education.notification.domain.Notification;
import com.codivora.education.notification.domain.SendResult;
import java.util.concurrent.atomic.AtomicInteger;

public final class RateLimitedChannel implements NotificationChannel {
  private final NotificationChannel inner;
  private final AtomicInteger tokens;

  public RateLimitedChannel(NotificationChannel inner, int capacity) {
    if (capacity < 1) {
      throw new IllegalArgumentException("capacity must be at least 1");
    }
    this.inner = inner;
    this.tokens = new AtomicInteger(capacity);
  }

  @Override
  public SendResult send(Notification notification, Message message) {
    if (tokens.getAndDecrement() <= 0) {
      tokens.incrementAndGet();
      return SendResult.throttled(type());
    }
    return inner.send(notification, message);
  }

  public int availableTokens() {
    return Math.max(0, tokens.get());
  }

  @Override
  public ChannelType type() {
    return inner.type();
  }
}
