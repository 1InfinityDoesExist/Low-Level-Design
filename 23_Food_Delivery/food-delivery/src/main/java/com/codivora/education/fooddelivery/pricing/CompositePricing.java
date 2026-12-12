package com.codivora.education.fooddelivery.pricing;

import com.codivora.education.fooddelivery.domain.Money;
import java.math.BigDecimal;

public final class CompositePricing implements PricingStrategy {
  private final double perKmFee;
  private final double taxPercent;

  public CompositePricing(double perKmFee, double taxPercent) {
    this.perKmFee = perKmFee;
    this.taxPercent = taxPercent;
  }

  @Override
  public Bill quote(Money itemsTotal, double distanceKm, double surgeMultiplier) {
    if (distanceKm < 0) {
      throw new IllegalArgumentException("distance must be non-negative");
    }
    if (surgeMultiplier < 1.0) {
      throw new IllegalArgumentException("surge multiplier must be at least 1.0");
    }
    Money baseFee = Money.of(BigDecimal.valueOf(perKmFee * distanceKm));
    Money deliveryFee = baseFee.scale(surgeMultiplier);
    Money subtotal = itemsTotal.plus(deliveryFee);
    Money tax = subtotal.percent(taxPercent);
    Money total = subtotal.plus(tax);
    return new Bill(itemsTotal, deliveryFee, surgeMultiplier, tax, total);
  }
}
