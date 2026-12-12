package com.codivora.education.ridesharing.pricing;

import com.codivora.education.ridesharing.domain.Money;

public interface PricingStrategy {
  Money quote(double distanceKm, double durationMinutes, double surgeMultiplier);
}
