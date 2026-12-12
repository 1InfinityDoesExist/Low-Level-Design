package com.codivora.education.notification.channel;

import com.codivora.education.notification.domain.ChannelType;
import com.codivora.education.notification.domain.Message;
import com.codivora.education.notification.domain.Notification;
import com.codivora.education.notification.domain.SendResult;
import java.util.concurrent.atomic.AtomicInteger;

public final class PushChannel implements NotificationChannel {
  private final AtomicInteger transientFailuresRemaining;

  public PushChannel() {
    this(0);
  }

  public PushChannel(int transientFailures) {
    this.transientFailuresRemaining = new AtomicInteger(transientFailures);
  }

  @Override
  public SendResult send(Notification notification, Message message) {
    if (transientFailuresRemaining.getAndUpdate(remaining -> Math.max(0, remaining - 1)) > 0) {
      throw new TransientChannelException("push gateway temporarily unavailable");
    }
    return SendResult.sent(ChannelType.PUSH, 1);
  }

  @Override
  public ChannelType type() {
    return ChannelType.PUSH;
  }
}
