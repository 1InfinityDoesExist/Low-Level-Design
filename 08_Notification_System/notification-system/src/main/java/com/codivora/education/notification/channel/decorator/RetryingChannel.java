package com.codivora.education.notification.channel.decorator;

import com.codivora.education.notification.channel.NotificationChannel;
import com.codivora.education.notification.channel.PermanentChannelException;
import com.codivora.education.notification.channel.TransientChannelException;
import com.codivora.education.notification.domain.ChannelType;
import com.codivora.education.notification.domain.Message;
import com.codivora.education.notification.domain.Notification;
import com.codivora.education.notification.domain.SendResult;
import java.util.concurrent.ThreadLocalRandom;

public final class RetryingChannel implements NotificationChannel {
  private final NotificationChannel inner;
  private final int maxAttempts;
  private final long baseBackoffMillis;

  public RetryingChannel(NotificationChannel inner, int maxAttempts, long baseBackoffMillis) {
    if (maxAttempts < 1) {
      throw new IllegalArgumentException("maxAttempts must be at least 1");
    }
    this.inner = inner;
    this.maxAttempts = maxAttempts;
    this.baseBackoffMillis = baseBackoffMillis;
  }

  @Override
  public SendResult send(Notification notification, Message message) {
    int attempt = 0;
    while (true) {
      attempt++;
      try {
        SendResult result = inner.send(notification, message);
        return new SendResult(type(), result.status(), attempt, result.detail());
      } catch (PermanentChannelException e) {
        return SendResult.deadLettered(type(), attempt, "permanent failure: " + e.getMessage());
      } catch (TransientChannelException e) {
        if (attempt >= maxAttempts) {
          return SendResult.deadLettered(type(), attempt, "retries exhausted: " + e.getMessage());
        }
        backoff(attempt);
      }
    }
  }

  private void backoff(int attempt) {
    long delay = baseBackoffMillis * (1L << (attempt - 1));
    long jitter = ThreadLocalRandom.current().nextLong(baseBackoffMillis + 1);
    try {
      Thread.sleep(delay + jitter);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
  }

  @Override
  public ChannelType type() {
    return inner.type();
  }
}
