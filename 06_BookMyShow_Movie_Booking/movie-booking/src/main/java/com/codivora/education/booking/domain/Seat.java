package com.codivora.education.booking.domain;

public record Seat(String id, String row, int col, SeatType seatType) {
  public Seat {
    if (id == null || id.isBlank()) {
      throw new IllegalArgumentException("seat id must not be blank");
    }
    if (seatType == null) {
      throw new IllegalArgumentException("seat type must not be null");
    }
  }

  public String label() {
    return row + col;
  }
}
