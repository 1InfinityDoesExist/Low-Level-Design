package com.codivora.education.booking.pricing;

import com.codivora.education.booking.domain.SeatType;
import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.Map;

public abstract class TierPricingStrategy implements PricingStrategy {
  private static final Map<SeatType, BigDecimal> BASE_PRICES = new EnumMap<>(SeatType.class);

  static {
    BASE_PRICES.put(SeatType.REGULAR, new BigDecimal("200"));
    BASE_PRICES.put(SeatType.PREMIUM, new BigDecimal("350"));
    BASE_PRICES.put(SeatType.RECLINER, new BigDecimal("500"));
  }

  protected BigDecimal baseFor(SeatType seatType) {
    return BASE_PRICES.get(seatType);
  }
}
