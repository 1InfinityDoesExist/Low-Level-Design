package com.codivora.education.booking.exception;

public class BookingNotFoundException extends RuntimeException {
  public BookingNotFoundException(String bookingId) {
    super("booking not found: " + bookingId);
  }
}
