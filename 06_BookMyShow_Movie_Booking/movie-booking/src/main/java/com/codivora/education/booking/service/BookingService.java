package com.codivora.education.booking.service;

import com.codivora.education.booking.domain.Booking;
import com.codivora.education.booking.domain.Payment;
import com.codivora.education.booking.domain.PaymentMode;
import com.codivora.education.booking.domain.Show;
import com.codivora.education.booking.domain.ShowSeat;
import com.codivora.education.booking.exception.BookingNotFoundException;
import com.codivora.education.booking.exception.SeatUnavailableException;
import com.codivora.education.booking.exception.ShowNotFoundException;
import com.codivora.education.booking.lock.SeatLockManager;
import com.codivora.education.booking.observer.BookingEvent;
import com.codivora.education.booking.observer.BookingEventPublisher;
import com.codivora.education.booking.observer.BookingEventType;
import com.codivora.education.booking.repository.BookingRepository;
import com.codivora.education.booking.repository.ShowRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class BookingService {
  private final ShowRepository showRepository;
  private final BookingRepository bookingRepository;
  private final SeatLockManager seatLockManager;
  private final PaymentService paymentService;
  private final BookingEventPublisher eventPublisher;
  private final Clock clock;
  private final Duration holdTtl;

  public BookingService(
      ShowRepository showRepository,
      BookingRepository bookingRepository,
      SeatLockManager seatLockManager,
      PaymentService paymentService,
      BookingEventPublisher eventPublisher,
      Clock clock,
      @Value("${booking.hold-ttl-seconds:300}") long holdTtlSeconds) {
    this.showRepository = showRepository;
    this.bookingRepository = bookingRepository;
    this.seatLockManager = seatLockManager;
    this.paymentService = paymentService;
    this.eventPublisher = eventPublisher;
    this.clock = clock;
    this.holdTtl = Duration.ofSeconds(holdTtlSeconds);
  }

  public Booking hold(String showId, List<String> seatIds, String userId, String idempotencyKey) {
    Booking replay = bookingRepository.findByIdempotencyKey(idempotencyKey).orElse(null);
    if (replay != null) {
      return replay;
    }
    Show show =
        showRepository.findShow(showId).orElseThrow(() -> new ShowNotFoundException(showId));
    Instant now = clock.instant();
    Instant expiresAt = now.plus(holdTtl);
    List<ShowSeat> claimed = seatLockManager.claimAll(show, seatIds, userId, expiresAt);
    BigDecimal amount =
        claimed.stream().map(ShowSeat::price).reduce(BigDecimal.ZERO, BigDecimal::add);
    List<String> claimedIds = claimed.stream().map(seat -> seat.seat().id()).toList();
    Booking booking =
        new Booking(
            "bkg-" + UUID.randomUUID(), userId, showId, claimedIds, amount, idempotencyKey, now);
    Booking winner = bookingRepository.putIfAbsentByKey(booking).orElse(null);
    if (winner != null) {
      seatLockManager.releaseAll(claimed, userId);
      return winner;
    }
    eventPublisher.publish(
        new BookingEvent(BookingEventType.SEAT_HELD, showId, claimedIds, userId));
    return booking;
  }

  public Booking confirm(String bookingId, PaymentMode mode) {
    Booking booking =
        bookingRepository
            .findById(bookingId)
            .orElseThrow(() -> new BookingNotFoundException(bookingId));
    if (booking.status() != com.codivora.education.booking.domain.BookingStatus.PENDING) {
      return booking;
    }
    Show show =
        showRepository
            .findShow(booking.showId())
            .orElseThrow(() -> new ShowNotFoundException(booking.showId()));
    Instant now = clock.instant();
    List<ShowSeat> seats = resolveSeats(show, booking.seatIds());
    if (!allConfirmable(seats, booking.userId(), now)) {
      booking.expire();
      eventPublisher.publish(
          new BookingEvent(
              BookingEventType.BOOKING_EXPIRED,
              booking.showId(),
              booking.seatIds(),
              booking.userId()));
      throw new SeatUnavailableException("hold expired for booking " + bookingId);
    }
    Payment payment = paymentService.pay(bookingId, mode, booking.amount());
    if (!confirmAll(seats, booking.userId(), now)) {
      Payment refunded = paymentService.refund(payment);
      booking.expire();
      booking.attachRefund(refunded);
      eventPublisher.publish(
          new BookingEvent(
              BookingEventType.BOOKING_EXPIRED,
              booking.showId(),
              booking.seatIds(),
              booking.userId()));
      throw new SeatUnavailableException("hold expired during payment for booking " + bookingId);
    }
    booking.confirm(payment);
    eventPublisher.publish(
        new BookingEvent(
            BookingEventType.BOOKING_CONFIRMED,
            booking.showId(),
            booking.seatIds(),
            booking.userId()));
    return booking;
  }

  public int sweep(String showId) {
    Show show =
        showRepository.findShow(showId).orElseThrow(() -> new ShowNotFoundException(showId));
    return seatLockManager.sweepExpired(show, clock.instant());
  }

  private List<ShowSeat> resolveSeats(Show show, List<String> seatIds) {
    return seatIds.stream()
        .map(
            seatId -> show.showSeat(seatId).orElseThrow(() -> new SeatUnavailableException(seatId)))
        .collect(Collectors.toList());
  }

  private boolean allConfirmable(List<ShowSeat> seats, String userId, Instant now) {
    return seats.stream().allMatch(seat -> seat.isConfirmable(userId, now));
  }

  private boolean confirmAll(List<ShowSeat> seats, String userId, Instant now) {
    return seats.stream().allMatch(seat -> seat.tryConfirm(userId, now));
  }
}
