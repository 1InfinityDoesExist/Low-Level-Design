package com.codivora.education.parkinglot.pricing;

import com.codivora.education.parkinglot.domain.Money;
import com.codivora.education.parkinglot.domain.Ticket;
import java.time.Instant;

public final class SlabbedPricing implements PricingStrategy {
  private final Money flatUpToSlab;
  private final Money perHourBeyondSlab;
  private final long slabHours;
  private final int graceMinutes;

  public SlabbedPricing(
      Money flatUpToSlab, Money perHourBeyondSlab, long slabHours, int graceMinutes) {
    this.flatUpToSlab = flatUpToSlab;
    this.perHourBeyondSlab = perHourBeyondSlab;
    this.slabHours = slabHours;
    this.graceMinutes = graceMinutes;
  }

  @Override
  public Money fee(Ticket ticket, Instant exit) {
    long hours = BillableHours.between(ticket, exit, graceMinutes);
    if (hours == 0L) {
      return Money.zero();
    }
    if (hours <= slabHours) {
      return flatUpToSlab;
    }
    return flatUpToSlab.plus(perHourBeyondSlab.times(hours - slabHours));
  }
}
