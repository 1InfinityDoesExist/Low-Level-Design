package com.codivora.education.notification.observer;

import com.codivora.education.notification.domain.User;
import java.util.Map;

public record DomainEvent(String type, User user, Map<String, Object> payload) {
  public DomainEvent {
    if (type == null || type.isBlank()) {
      throw new IllegalArgumentException("event type required");
    }
    payload = Map.copyOf(payload);
  }
}
