package com.codivora.education.hotel.pricing;

import com.codivora.education.hotel.domain.DateRange;
import com.codivora.education.hotel.domain.Money;
import com.codivora.education.hotel.domain.RoomType;
import java.time.DayOfWeek;
import java.time.LocalDate;

public final class SeasonalWeekendPricing implements PricingStrategy {
  private final String weekendMultiplier;

  public SeasonalWeekendPricing(String weekendMultiplier) {
    this.weekendMultiplier = weekendMultiplier;
  }

  @Override
  public Money price(RoomType roomType, DateRange range) {
    return range.nightsList().stream()
        .map(night -> nightlyRate(roomType, night))
        .reduce(Money.zero(), Money::plus);
  }

  private Money nightlyRate(RoomType roomType, LocalDate night) {
    Money base = roomType.basePrice();
    return isWeekend(night) ? base.multipliedBy(weekendMultiplier) : base;
  }

  private boolean isWeekend(LocalDate night) {
    DayOfWeek day = night.getDayOfWeek();
    return day == DayOfWeek.FRIDAY || day == DayOfWeek.SATURDAY;
  }
}
