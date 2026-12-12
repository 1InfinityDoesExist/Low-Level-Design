package com.codivora.education.hotel.domain;

import java.time.Instant;
import java.util.Objects;

public final class Booking {
  private final String id;
  private final String guestName;
  private final RoomType roomType;
  private final DateRange range;
  private final Money totalPrice;
  private final String idempotencyKey;
  private final Instant heldUntil;
  private BookingStatus status;

  public Booking(
      String id,
      String guestName,
      RoomType roomType,
      DateRange range,
      Money totalPrice,
      String idempotencyKey,
      Instant heldUntil) {
    this.id = Objects.requireNonNull(id, "id");
    this.guestName = Objects.requireNonNull(guestName, "guestName");
    this.roomType = Objects.requireNonNull(roomType, "roomType");
    this.range = Objects.requireNonNull(range, "range");
    this.totalPrice = Objects.requireNonNull(totalPrice, "totalPrice");
    this.idempotencyKey = Objects.requireNonNull(idempotencyKey, "idempotencyKey");
    this.heldUntil = Objects.requireNonNull(heldUntil, "heldUntil");
    this.status = BookingStatus.HELD;
  }

  public String id() {
    return id;
  }

  public String guestName() {
    return guestName;
  }

  public RoomType roomType() {
    return roomType;
  }

  public DateRange range() {
    return range;
  }

  public Money totalPrice() {
    return totalPrice;
  }

  public String idempotencyKey() {
    return idempotencyKey;
  }

  public BookingStatus status() {
    return status;
  }

  public boolean isHoldExpired(Instant now) {
    return status == BookingStatus.HELD && now.isAfter(heldUntil);
  }

  public void confirm() {
    requireStatus(BookingStatus.HELD, "confirm");
    status = BookingStatus.CONFIRMED;
  }

  public void checkIn() {
    requireStatus(BookingStatus.CONFIRMED, "check-in");
    status = BookingStatus.CHECKED_IN;
  }

  public void checkOut() {
    requireStatus(BookingStatus.CHECKED_IN, "check-out");
    status = BookingStatus.CHECKED_OUT;
  }

  public void cancel() {
    if (status != BookingStatus.HELD && status != BookingStatus.CONFIRMED) {
      throw new IllegalStateException("cannot cancel from status " + status);
    }
    status = BookingStatus.CANCELLED;
  }

  private void requireStatus(BookingStatus expected, String action) {
    if (status != expected) {
      throw new IllegalStateException("cannot " + action + " from status " + status);
    }
  }
}
