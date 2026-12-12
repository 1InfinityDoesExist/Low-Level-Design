package com.codivora.education.hotel.dto;

import com.codivora.education.hotel.domain.Booking;

public record BookingView(
    String bookingId,
    String guestName,
    String roomType,
    String checkIn,
    String checkOut,
    long nights,
    String totalPrice,
    String status) {
  public static BookingView from(Booking booking) {
    return new BookingView(
        booking.id(),
        booking.guestName(),
        booking.roomType().name(),
        booking.range().checkIn().toString(),
        booking.range().checkOut().toString(),
        booking.range().nights(),
        booking.totalPrice().toString(),
        booking.status().name());
  }
}
