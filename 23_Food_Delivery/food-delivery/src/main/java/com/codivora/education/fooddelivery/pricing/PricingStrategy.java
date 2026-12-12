package com.codivora.education.fooddelivery.pricing;

import com.codivora.education.fooddelivery.domain.Money;

public interface PricingStrategy {
  Bill quote(Money itemsTotal, double distanceKm, double surgeMultiplier);
}
