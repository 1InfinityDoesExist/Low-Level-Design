package com.codivora.education.hotel.observer;

import com.codivora.education.hotel.domain.Booking;

public interface BookingObserver {
  void onConfirmed(Booking booking);
}
