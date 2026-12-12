package com.codivora.education.parkinglot.pricing;

import com.codivora.education.parkinglot.domain.Money;
import com.codivora.education.parkinglot.domain.Ticket;
import java.time.Instant;

public final class HourlyPricing implements PricingStrategy {
  private final Money ratePerHour;
  private final int graceMinutes;

  public HourlyPricing(Money ratePerHour, int graceMinutes) {
    this.ratePerHour = ratePerHour;
    this.graceMinutes = graceMinutes;
  }

  @Override
  public Money fee(Ticket ticket, Instant exit) {
    long hours = BillableHours.between(ticket, exit, graceMinutes);
    return ratePerHour.times(hours);
  }
}
