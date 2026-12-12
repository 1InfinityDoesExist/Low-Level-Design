package com.codivora.education.hotel.controller;

import com.codivora.education.hotel.domain.Booking;
import com.codivora.education.hotel.domain.DateRange;
import com.codivora.education.hotel.domain.Money;
import com.codivora.education.hotel.domain.RoomType;
import com.codivora.education.hotel.dto.AvailabilityView;
import com.codivora.education.hotel.dto.BookRequest;
import com.codivora.education.hotel.dto.BookingView;
import com.codivora.education.hotel.dto.CancelView;
import com.codivora.education.hotel.service.HotelService;
import jakarta.validation.Valid;
import java.time.Instant;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/hotel")
public class HotelController {
  private final HotelService hotelService;

  public HotelController(HotelService hotelService) {
    this.hotelService = hotelService;
  }

  @GetMapping("/availability")
  public AvailabilityView availability(
      @RequestParam String roomTypeId,
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkIn,
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkOut) {
    DateRange range = new DateRange(checkIn, checkOut);
    RoomType type = hotelService.roomType(roomTypeId);
    int units = hotelService.availableUnits(roomTypeId, range);
    Money price = units > 0 ? hotelService.quote(roomTypeId, range) : Money.zero();
    return new AvailabilityView(
        type.id(),
        type.name(),
        checkIn.toString(),
        checkOut.toString(),
        range.nights(),
        units,
        price.toString());
  }

  @PostMapping("/bookings")
  public ResponseEntity<BookingView> book(@Valid @RequestBody BookRequest request) {
    DateRange range = new DateRange(request.checkIn(), request.checkOut());
    Booking booking =
        hotelService.book(
            request.guestName(),
            request.roomTypeId(),
            range,
            request.idempotencyKey(),
            Instant.now());
    return ResponseEntity.status(HttpStatus.CREATED).body(BookingView.from(booking));
  }

  @GetMapping("/bookings/{bookingId}")
  public BookingView get(@PathVariable String bookingId) {
    return BookingView.from(hotelService.require(bookingId));
  }

  @PostMapping("/bookings/{bookingId}/confirm")
  public BookingView confirm(@PathVariable String bookingId) {
    return BookingView.from(hotelService.confirm(bookingId));
  }

  @PostMapping("/bookings/{bookingId}/cancel")
  public CancelView cancel(@PathVariable String bookingId) {
    Money refund = hotelService.cancel(bookingId, Instant.now());
    Booking booking = hotelService.require(bookingId);
    return new CancelView(booking.id(), booking.status().name(), refund.toString());
  }
}
