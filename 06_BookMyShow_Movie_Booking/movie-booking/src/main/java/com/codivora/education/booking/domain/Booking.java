package com.codivora.education.booking.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

public final class Booking {
  private final String id;
  private final String userId;
  private final String showId;
  private final List<String> seatIds;
  private final BigDecimal amount;
  private final String idempotencyKey;
  private final Instant createdAt;
  private BookingStatus status;
  private Payment payment;

  public Booking(
      String id,
      String userId,
      String showId,
      List<String> seatIds,
      BigDecimal amount,
      String idempotencyKey,
      Instant createdAt) {
    if (seatIds == null || seatIds.isEmpty()) {
      throw new IllegalArgumentException("a booking must hold at least one seat");
    }
    if (idempotencyKey == null || idempotencyKey.isBlank()) {
      throw new IllegalArgumentException("idempotency key must not be blank");
    }
    this.id = id;
    this.userId = userId;
    this.showId = showId;
    this.seatIds = List.copyOf(seatIds);
    this.amount = amount;
    this.idempotencyKey = idempotencyKey;
    this.createdAt = createdAt;
    this.status = BookingStatus.PENDING;
  }

  public void confirm(Payment confirmedPayment) {
    requirePending();
    this.payment = confirmedPayment;
    this.status = BookingStatus.CONFIRMED;
  }

  public void expire() {
    requirePending();
    this.status = BookingStatus.EXPIRED;
  }

  public void cancel() {
    if (status != BookingStatus.CONFIRMED && status != BookingStatus.PENDING) {
      throw new IllegalStateException("only pending or confirmed bookings can be cancelled");
    }
    this.status = BookingStatus.CANCELLED;
  }

  public void attachRefund(Payment refundedPayment) {
    this.payment = refundedPayment;
  }

  private void requirePending() {
    if (status != BookingStatus.PENDING) {
      throw new IllegalStateException("booking is no longer pending: " + status);
    }
  }

  public String id() {
    return id;
  }

  public String userId() {
    return userId;
  }

  public String showId() {
    return showId;
  }

  public List<String> seatIds() {
    return seatIds;
  }

  public BigDecimal amount() {
    return amount;
  }

  public String idempotencyKey() {
    return idempotencyKey;
  }

  public Instant createdAt() {
    return createdAt;
  }

  public BookingStatus status() {
    return status;
  }

  public Optional<Payment> payment() {
    return Optional.ofNullable(payment);
  }
}
