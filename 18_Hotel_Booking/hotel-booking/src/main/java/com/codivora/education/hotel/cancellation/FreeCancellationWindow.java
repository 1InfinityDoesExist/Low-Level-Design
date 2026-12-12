package com.codivora.education.hotel.cancellation;

import com.codivora.education.hotel.domain.Booking;
import com.codivora.education.hotel.domain.Money;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;

public final class FreeCancellationWindow implements CancellationPolicy {
  private static final ZoneId ZONE = ZoneId.of("Asia/Kolkata");
  private final long freeDaysBefore;
  private final String penaltyPercent;

  public FreeCancellationWindow(long freeDaysBefore, String penaltyPercent) {
    this.freeDaysBefore = freeDaysBefore;
    this.penaltyPercent = penaltyPercent;
  }

  @Override
  public Money refund(Booking booking, Instant now) {
    LocalDate today = LocalDate.ofInstant(now, ZONE);
    long daysBefore = ChronoUnit.DAYS.between(today, booking.range().checkIn());
    if (daysBefore >= freeDaysBefore) {
      return booking.totalPrice();
    }
    Money penalty = booking.totalPrice().percent(penaltyPercent);
    return booking.totalPrice().plus(penalty.times(-1));
  }
}
