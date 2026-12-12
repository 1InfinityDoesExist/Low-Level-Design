package com.codivora.education.booking.pricing;

import com.codivora.education.booking.domain.SeatType;
import java.math.BigDecimal;
import java.time.Instant;

public class BasePricing extends TierPricingStrategy {
  @Override
  public BigDecimal price(SeatType seatType, Instant showStart) {
    return baseFor(seatType);
  }
}
