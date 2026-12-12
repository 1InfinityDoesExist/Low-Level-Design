package com.codivora.education.booking.observer;

import java.util.List;

public record BookingEvent(
    BookingEventType type, String showId, List<String> seatIds, String userId) {
  public BookingEvent {
    seatIds = List.copyOf(seatIds);
  }
}
