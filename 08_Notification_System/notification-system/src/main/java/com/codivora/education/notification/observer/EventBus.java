package com.codivora.education.notification.observer;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public final class EventBus {
  private final Map<String, List<EventListener>> listeners = new ConcurrentHashMap<>();

  public void subscribe(String eventType, EventListener listener) {
    listeners.computeIfAbsent(eventType, key -> new CopyOnWriteArrayList<>()).add(listener);
  }

  public void publish(DomainEvent event) {
    listeners.getOrDefault(event.type(), List.of()).forEach(listener -> listener.onEvent(event));
  }
}
