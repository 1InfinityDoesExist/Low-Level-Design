package com.codivora.education.hotel.observer;

import com.codivora.education.hotel.domain.Booking;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.springframework.stereotype.Component;

@Component
public class ConfirmationNotifier implements BookingObserver {
  private final List<String> sent = new CopyOnWriteArrayList<>();

  @Override
  public void onConfirmed(Booking booking) {
    sent.add(
        "confirmation to "
            + booking.guestName()
            + " for "
            + booking.roomType().name()
            + " "
            + booking.range()
            + " total "
            + booking.totalPrice());
  }

  public List<String> sent() {
    return List.copyOf(sent);
  }
}
