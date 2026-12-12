package com.codivora.education.library.event;

import java.util.List;
import org.springframework.stereotype.Component;

@Component
public final class ReturnEventPublisher {
  private final List<ReturnListener> listeners;

  public ReturnEventPublisher(List<ReturnListener> listeners) {
    this.listeners = List.copyOf(listeners);
  }

  public void publish(CopyReturnedEvent event) {
    listeners.forEach(listener -> listener.onCopyReturned(event));
  }
}
