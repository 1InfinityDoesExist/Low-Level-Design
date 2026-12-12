package com.codivora.education.booking.pricing;

import com.codivora.education.booking.domain.SeatType;
import java.math.BigDecimal;

public abstract class TierPricingStrategy implements PricingStrategy {
  protected BigDecimal baseFor(SeatType seatType) {
    return switch (seatType) {
      case REGULAR -> new BigDecimal("200");
      case PREMIUM -> new BigDecimal("350");
      case RECLINER -> new BigDecimal("500");
    };
  }
}
