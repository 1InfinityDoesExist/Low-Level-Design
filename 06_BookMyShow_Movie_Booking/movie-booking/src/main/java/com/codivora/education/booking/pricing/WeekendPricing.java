package com.codivora.education.booking.pricing;

import com.codivora.education.booking.domain.SeatType;
import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Set;

public class WeekendPricing extends TierPricingStrategy {
  private static final Set<DayOfWeek> WEEKEND = Set.of(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY);
  private static final BigDecimal SURGE = new BigDecimal("1.25");
  private final ZoneId zone;

  public WeekendPricing(ZoneId zone) {
    this.zone = zone;
  }

  @Override
  public BigDecimal price(SeatType seatType, Instant showStart) {
    BigDecimal base = baseFor(seatType);
    DayOfWeek day = showStart.atZone(zone).getDayOfWeek();
    return WEEKEND.contains(day) ? base.multiply(SURGE) : base;
  }
}
