package com.codivora.education.parkinglot.pricing;

import com.codivora.education.parkinglot.domain.Money;
import com.codivora.education.parkinglot.domain.Ticket;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;

public final class WeekendSurchargePricing implements PricingStrategy {
  private final PricingStrategy delegate;
  private final long surchargePercent;
  private final ZoneId zone;

  public WeekendSurchargePricing(PricingStrategy delegate, long surchargePercent, ZoneId zone) {
    this.delegate = delegate;
    this.surchargePercent = surchargePercent;
    this.zone = zone;
  }

  @Override
  public Money fee(Ticket ticket, Instant exit) {
    Money base = delegate.fee(ticket, exit);
    return isWeekend(exit) ? base.surcharge(surchargePercent) : base;
  }

  private boolean isWeekend(Instant exit) {
    DayOfWeek day = ZonedDateTime.ofInstant(exit, zone).getDayOfWeek();
    return day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY;
  }
}
