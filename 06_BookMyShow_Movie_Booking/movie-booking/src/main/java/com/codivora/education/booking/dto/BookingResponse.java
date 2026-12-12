package com.codivora.education.booking.dto;

import com.codivora.education.booking.domain.Booking;
import com.codivora.education.booking.domain.BookingStatus;
import java.math.BigDecimal;
import java.util.List;

public record BookingResponse(
    String bookingId, BookingStatus status, List<String> seatIds, BigDecimal amount, String txnId) {
  public static BookingResponse from(Booking booking) {
    String txnId = booking.payment().map(payment -> payment.txnId()).orElse(null);
    return new BookingResponse(
        booking.id(), booking.status(), booking.seatIds(), booking.amount(), txnId);
  }
}
