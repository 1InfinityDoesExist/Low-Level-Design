package com.codivora.education.notification.channel;

import com.codivora.education.notification.domain.ChannelType;
import com.codivora.education.notification.domain.Message;
import com.codivora.education.notification.domain.Notification;
import com.codivora.education.notification.domain.SendResult;

public final class EmailChannel implements NotificationChannel {
  @Override
  public SendResult send(Notification notification, Message message) {
    String email = notification.recipient().email();
    if (email == null || email.isBlank()) {
      throw new PermanentChannelException("missing email address");
    }
    return SendResult.sent(ChannelType.EMAIL, 1);
  }

  @Override
  public ChannelType type() {
    return ChannelType.EMAIL;
  }
}
