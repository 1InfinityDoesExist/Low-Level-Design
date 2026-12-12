package com.codivora.education.hotel.pricing;

import com.codivora.education.hotel.domain.DateRange;
import com.codivora.education.hotel.domain.Money;
import com.codivora.education.hotel.domain.RoomType;

public final class FlatNightlyPricing implements PricingStrategy {
  @Override
  public Money price(RoomType roomType, DateRange range) {
    return roomType.basePrice().times(range.nights());
  }
}
