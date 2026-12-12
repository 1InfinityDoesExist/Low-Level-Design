package com.codivora.education.booking.exception;

public class SeatUnavailableException extends RuntimeException {
  public SeatUnavailableException(String seatId) {
    super("seat is not available: " + seatId);
  }
}
