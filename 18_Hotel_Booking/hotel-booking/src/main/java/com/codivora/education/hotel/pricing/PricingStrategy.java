package com.codivora.education.hotel.pricing;

import com.codivora.education.hotel.domain.DateRange;
import com.codivora.education.hotel.domain.Money;
import com.codivora.education.hotel.domain.RoomType;

public interface PricingStrategy {
  Money price(RoomType roomType, DateRange range);
}
