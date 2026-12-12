package com.codivora.education.notification.factory;

import com.codivora.education.notification.channel.NotificationChannel;
import com.codivora.education.notification.domain.ChannelType;
import java.util.EnumMap;
import java.util.Map;

public final class ChannelRegistry {
  private final Map<ChannelType, NotificationChannel> channels = new EnumMap<>(ChannelType.class);

  public void register(NotificationChannel channel) {
    channels.put(channel.type(), channel);
  }

  public NotificationChannel get(ChannelType type) {
    NotificationChannel channel = channels.get(type);
    if (channel == null) {
      throw new IllegalArgumentException("no channel registered for " + type);
    }
    return channel;
  }

  public boolean supports(ChannelType type) {
    return channels.containsKey(type);
  }
}
