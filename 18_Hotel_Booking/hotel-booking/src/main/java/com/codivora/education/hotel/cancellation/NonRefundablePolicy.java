package com.codivora.education.hotel.cancellation;

import com.codivora.education.hotel.domain.Booking;
import com.codivora.education.hotel.domain.Money;
import java.time.Instant;

public final class NonRefundablePolicy implements CancellationPolicy {
  @Override
  public Money refund(Booking booking, Instant now) {
    return Money.zero();
  }
}
