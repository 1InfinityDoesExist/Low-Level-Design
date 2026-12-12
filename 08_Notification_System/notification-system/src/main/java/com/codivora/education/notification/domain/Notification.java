package com.codivora.education.notification.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public record Notification(
    String id,
    User recipient,
    String eventType,
    Map<String, Object> payload,
    Priority priority,
    List<ChannelType> channels,
    String locale) {

  public Notification {
    Objects.requireNonNull(recipient, "recipient");
    if (eventType == null || eventType.isBlank()) {
      throw new IllegalArgumentException("eventType required");
    }
    payload = Map.copyOf(payload);
    channels = List.copyOf(channels);
    if (channels.isEmpty()) {
      throw new IllegalArgumentException("at least one channel required");
    }
  }

  public static Builder builder() {
    return new Builder();
  }

  public static final class Builder {
    private String id = UUID.randomUUID().toString();
    private User recipient;
    private String eventType;
    private Map<String, Object> payload = Map.of();
    private Priority priority = Priority.MEDIUM;
    private final List<ChannelType> channels = new ArrayList<>();
    private String locale = "en";

    public Builder id(String id) {
      this.id = id;
      return this;
    }

    public Builder to(User recipient) {
      this.recipient = recipient;
      return this;
    }

    public Builder event(String eventType) {
      this.eventType = eventType;
      return this;
    }

    public Builder payload(Map<String, Object> payload) {
      this.payload = payload;
      return this;
    }

    public Builder priority(Priority priority) {
      this.priority = priority;
      return this;
    }

    public Builder channels(ChannelType... channels) {
      this.channels.addAll(List.of(channels));
      return this;
    }

    public Builder locale(String locale) {
      this.locale = locale;
      return this;
    }

    public Notification build() {
      return new Notification(id, recipient, eventType, payload, priority, channels, locale);
    }
  }
}
