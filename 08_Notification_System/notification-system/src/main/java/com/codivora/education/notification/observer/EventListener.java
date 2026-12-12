package com.codivora.education.notification.observer;

public interface EventListener {
  void onEvent(DomainEvent event);
}
