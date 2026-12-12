package com.codivora.education.booking.observer;

import org.springframework.stereotype.Component;

@Component
public class NotificationObserver implements BookingObserver {
  @Override
  public void onEvent(BookingEvent event) {
    if (event.type() == BookingEventType.BOOKING_CONFIRMED) {
      System.out.println(
          "  [notify] email + SMS to " + event.userId() + " for seats " + event.seatIds());
    }
  }
}
