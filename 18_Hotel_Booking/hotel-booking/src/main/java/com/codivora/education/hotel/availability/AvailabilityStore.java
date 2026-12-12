package com.codivora.education.hotel.availability;

import com.codivora.education.hotel.domain.DateRange;
import java.time.LocalDate;

public interface AvailabilityStore {
  boolean reserveRange(String roomTypeId, DateRange range, int capacity);

  void releaseRange(String roomTypeId, DateRange range);

  int sold(String roomTypeId, LocalDate night);
}
