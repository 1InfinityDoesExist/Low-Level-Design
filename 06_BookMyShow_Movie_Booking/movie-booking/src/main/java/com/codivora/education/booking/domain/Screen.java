package com.codivora.education.booking.domain;

import java.util.List;

public record Screen(String id, String name, List<Seat> seats) {
  public Screen {
    if (seats == null || seats.isEmpty()) {
      throw new IllegalArgumentException("a screen must have at least one seat");
    }
    seats = List.copyOf(seats);
  }
}
