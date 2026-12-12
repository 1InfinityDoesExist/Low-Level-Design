package com.codivora.education.notification.channel;

import com.codivora.education.notification.domain.ChannelType;
import com.codivora.education.notification.domain.Message;
import com.codivora.education.notification.domain.Notification;
import com.codivora.education.notification.domain.SendResult;

public interface NotificationChannel {
  SendResult send(Notification notification, Message message);

  ChannelType type();
}
