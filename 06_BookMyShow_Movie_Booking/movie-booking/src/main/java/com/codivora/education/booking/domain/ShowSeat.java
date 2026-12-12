package com.codivora.education.booking.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;

public final class ShowSeat {
  private final String showId;
  private final Seat seat;
  private final BigDecimal price;
  private SeatStatus status;
  private String heldBy;
  private Instant holdExpiresAt;
  private long version;

  public ShowSeat(String showId, Seat seat, BigDecimal price) {
    if (showId == null || showId.isBlank()) {
      throw new IllegalArgumentException("showId must not be blank");
    }
    if (seat == null) {
      throw new IllegalArgumentException("seat must not be null");
    }
    if (price == null || price.signum() < 0) {
      throw new IllegalArgumentException("price must not be negative");
    }
    this.showId = showId;
    this.seat = seat;
    this.price = price;
    this.status = SeatStatus.AVAILABLE;
    this.version = 0;
  }

  public synchronized boolean tryHold(String userId, Instant expiresAt) {
    if (status != SeatStatus.AVAILABLE) {
      return false;
    }
    status = SeatStatus.HELD;
    heldBy = userId;
    holdExpiresAt = expiresAt;
    version++;
    return true;
  }

  public synchronized boolean tryConfirm(String userId, Instant now) {
    if (status != SeatStatus.HELD || !userId.equals(heldBy)) {
      return false;
    }
    if (holdExpiresAt == null || !holdExpiresAt.isAfter(now)) {
      releaseInternal();
      return false;
    }
    status = SeatStatus.BOOKED;
    holdExpiresAt = null;
    version++;
    return true;
  }

  public synchronized boolean isConfirmable(String userId, Instant now) {
    return status == SeatStatus.HELD
        && userId.equals(heldBy)
        && holdExpiresAt != null
        && holdExpiresAt.isAfter(now);
  }

  public synchronized boolean releaseIfExpired(Instant now) {
    if (status == SeatStatus.HELD && (holdExpiresAt == null || !holdExpiresAt.isAfter(now))) {
      releaseInternal();
      return true;
    }
    return false;
  }

  public synchronized void releaseHold(String userId) {
    if (status == SeatStatus.HELD && userId.equals(heldBy)) {
      releaseInternal();
    }
  }

  private void releaseInternal() {
    status = SeatStatus.AVAILABLE;
    heldBy = null;
    holdExpiresAt = null;
    version++;
  }

  public String showId() {
    return showId;
  }

  public Seat seat() {
    return seat;
  }

  public BigDecimal price() {
    return price;
  }

  public synchronized SeatStatus status() {
    return status;
  }

  public synchronized Optional<String> heldBy() {
    return Optional.ofNullable(heldBy);
  }

  public synchronized Optional<Instant> holdExpiresAt() {
    return Optional.ofNullable(holdExpiresAt);
  }

  public synchronized long version() {
    return version;
  }
}
