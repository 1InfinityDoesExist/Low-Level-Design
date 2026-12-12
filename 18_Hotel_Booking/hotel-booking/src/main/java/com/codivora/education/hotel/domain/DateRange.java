package com.codivora.education.hotel.domain;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Objects;

public record DateRange(LocalDate checkIn, LocalDate checkOut) {
  public DateRange {
    Objects.requireNonNull(checkIn, "checkIn");
    Objects.requireNonNull(checkOut, "checkOut");
    if (!checkOut.isAfter(checkIn)) {
      throw new IllegalArgumentException(
          "checkOut must be after checkIn: " + checkIn + " -> " + checkOut);
    }
  }

  public long nights() {
    return ChronoUnit.DAYS.between(checkIn, checkOut);
  }

  public List<LocalDate> nightsList() {
    return checkIn.datesUntil(checkOut).toList();
  }

  public boolean overlaps(DateRange other) {
    return checkIn.isBefore(other.checkOut) && other.checkIn.isBefore(checkOut);
  }

  @Override
  public String toString() {
    return "[" + checkIn + ", " + checkOut + ")";
  }
}
