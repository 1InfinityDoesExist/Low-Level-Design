package com.codivora.education.ridesharing.pricing;

import com.codivora.education.ridesharing.domain.Money;
import java.math.BigDecimal;

public final class LinearSurgePricing implements PricingStrategy {
  private final Money base;
  private final double perKm;
  private final double perMinute;

  public LinearSurgePricing(Money base, double perKm, double perMinute) {
    this.base = base;
    this.perKm = perKm;
    this.perMinute = perMinute;
  }

  @Override
  public Money quote(double distanceKm, double durationMinutes, double surgeMultiplier) {
    if (distanceKm < 0 || durationMinutes < 0) {
      throw new IllegalArgumentException("distance and duration must be non-negative");
    }
    if (surgeMultiplier < 1.0) {
      throw new IllegalArgumentException("surge multiplier must be at least 1.0");
    }
    Money fare =
        base.plus(Money.of(BigDecimal.valueOf(perKm * distanceKm)))
            .plus(Money.of(BigDecimal.valueOf(perMinute * durationMinutes)));
    return fare.times(surgeMultiplier);
  }
}
