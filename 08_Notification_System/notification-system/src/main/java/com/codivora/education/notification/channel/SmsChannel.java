package com.codivora.education.notification.channel;

import com.codivora.education.notification.domain.ChannelType;
import com.codivora.education.notification.domain.Message;
import com.codivora.education.notification.domain.Notification;
import com.codivora.education.notification.domain.SendResult;

public final class SmsChannel implements NotificationChannel {
  @Override
  public SendResult send(Notification notification, Message message) {
    String phone = notification.recipient().phone();
    if (phone == null || phone.isBlank()) {
      throw new PermanentChannelException("invalid phone number");
    }
    return SendResult.sent(ChannelType.SMS, 1);
  }

  @Override
  public ChannelType type() {
    return ChannelType.SMS;
  }
}
