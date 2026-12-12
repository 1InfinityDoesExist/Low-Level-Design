package com.codivora.education.booking.observer;

import org.springframework.stereotype.Component;

@Component
public class SeatMapObserver implements BookingObserver {
  @Override
  public void onEvent(BookingEvent event) {
    System.out.println(
        "  [seat-map] push "
            + event.type()
            + " show="
            + event.showId()
            + " seats="
            + event.seatIds());
  }
}
