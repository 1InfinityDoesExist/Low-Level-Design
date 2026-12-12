package com.codivora.education.notification.domain;

public record SendResult(ChannelType channel, DeliveryStatus status, int attempts, String detail) {
  public static SendResult sent(ChannelType channel, int attempts) {
    return new SendResult(channel, DeliveryStatus.SENT, attempts, "delivered");
  }

  public static SendResult skipped(ChannelType channel, String reason) {
    return new SendResult(channel, DeliveryStatus.SKIPPED, 0, reason);
  }

  public static SendResult throttled(ChannelType channel) {
    return new SendResult(channel, DeliveryStatus.THROTTLED, 0, "rate limit exceeded");
  }

  public static SendResult deadLettered(ChannelType channel, int attempts, String reason) {
    return new SendResult(channel, DeliveryStatus.DEAD_LETTERED, attempts, reason);
  }
}
