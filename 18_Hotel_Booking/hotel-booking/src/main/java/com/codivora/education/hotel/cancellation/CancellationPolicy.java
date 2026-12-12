package com.codivora.education.hotel.cancellation;

import com.codivora.education.hotel.domain.Booking;
import com.codivora.education.hotel.domain.Money;
import java.time.Instant;

public interface CancellationPolicy {
  Money refund(Booking booking, Instant now);
}
