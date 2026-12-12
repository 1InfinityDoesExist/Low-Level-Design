package com.codivora.education.booking.controller;

import com.codivora.education.booking.domain.Booking;
import com.codivora.education.booking.dto.BookingResponse;
import com.codivora.education.booking.dto.ConfirmRequest;
import com.codivora.education.booking.dto.HoldRequest;
import com.codivora.education.booking.exception.BookingNotFoundException;
import com.codivora.education.booking.repository.BookingRepository;
import com.codivora.education.booking.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/bookings")
public class BookingController {
  private final BookingService bookingService;
  private final BookingRepository bookingRepository;

  public BookingController(BookingService bookingService, BookingRepository bookingRepository) {
    this.bookingService = bookingService;
    this.bookingRepository = bookingRepository;
  }

  @PostMapping("/hold")
  public ResponseEntity<BookingResponse> hold(@Valid @RequestBody HoldRequest request) {
    Booking booking =
        bookingService.hold(
            request.showId(), request.seatIds(), request.userId(), request.idempotencyKey());
    return ResponseEntity.status(HttpStatus.CREATED).body(BookingResponse.from(booking));
  }

  @PostMapping("/confirm")
  public BookingResponse confirm(@Valid @RequestBody ConfirmRequest request) {
    return BookingResponse.from(bookingService.confirm(request.bookingId(), request.mode()));
  }

  @GetMapping("/{bookingId}")
  public BookingResponse get(@PathVariable String bookingId) {
    Booking booking =
        bookingRepository
            .findById(bookingId)
            .orElseThrow(() -> new BookingNotFoundException(bookingId));
    return BookingResponse.from(booking);
  }
}
