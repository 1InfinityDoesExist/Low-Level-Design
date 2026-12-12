package com.codivora.education.booking.observer;

import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class BookingEventPublisher {
  private final List<BookingObserver> observers;

  public BookingEventPublisher(List<BookingObserver> observers) {
    this.observers = List.copyOf(observers);
  }

  public void publish(BookingEvent event) {
    observers.forEach(observer -> observer.onEvent(event));
  }
}
