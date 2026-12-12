package com.codivora.education.notification.channel.decorator;

import com.codivora.education.notification.channel.NotificationChannel;
import com.codivora.education.notification.domain.ChannelType;
import com.codivora.education.notification.domain.Message;
import com.codivora.education.notification.domain.Notification;
import com.codivora.education.notification.domain.SendResult;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public final class LoggingChannel implements NotificationChannel {
  private final NotificationChannel inner;
  private final List<String> log = new CopyOnWriteArrayList<>();

  public LoggingChannel(NotificationChannel inner) {
    this.inner = inner;
  }

  @Override
  public SendResult send(Notification notification, Message message) {
    log.add("send " + type() + " to " + notification.recipient().id());
    SendResult result = inner.send(notification, message);
    log.add("result " + type() + " -> " + result.status() + " in " + result.attempts() + " try");
    return result;
  }

  public List<String> log() {
    return List.copyOf(log);
  }

  @Override
  public ChannelType type() {
    return inner.type();
  }
}
