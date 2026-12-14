package com.codivora.education.hotel.service;

import com.codivora.education.hotel.availability.AvailabilityStore;
import com.codivora.education.hotel.cancellation.CancellationPolicy;
import com.codivora.education.hotel.domain.Booking;
import com.codivora.education.hotel.domain.DateRange;
import com.codivora.education.hotel.domain.Money;
import com.codivora.education.hotel.domain.RoomType;
import com.codivora.education.hotel.exception.BookingNotFoundException;
import com.codivora.education.hotel.exception.NoAvailabilityException;
import com.codivora.education.hotel.observer.BookingObserver;
import com.codivora.education.hotel.pricing.PricingStrategy;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;

@Service
public class HotelService {
  private static final Duration HOLD_DURATION = Duration.ofMinutes(10);

  private final AvailabilityStore availability;
  private final PricingStrategy pricing;
  private final CancellationPolicy cancellationPolicy;
  private final List<BookingObserver> observers;
  private final ConcurrentHashMap<String, RoomType> roomTypes = new ConcurrentHashMap<>();
  private final ConcurrentHashMap<String, Booking> bookings = new ConcurrentHashMap<>();
  private final ConcurrentHashMap<String, String> bookingIdByKey = new ConcurrentHashMap<>();

  public HotelService(
      AvailabilityStore availability,
      PricingStrategy pricing,
      CancellationPolicy cancellationPolicy,
      List<BookingObserver> observers) {
    this.availability = availability;
    this.pricing = pricing;
    this.cancellationPolicy = cancellationPolicy;
    this.observers = List.copyOf(observers);
  }

  public void registerRoomType(RoomType roomType) {
    roomTypes.put(roomType.id(), roomType);
  }

  public RoomType roomType(String roomTypeId) {
    RoomType type = roomTypes.get(roomTypeId);
    if (type == null) {
      throw new IllegalArgumentException("unknown room type: " + roomTypeId);
    }
    return type;
  }

  public Money quote(String roomTypeId, DateRange range) {
    return pricing.price(roomType(roomTypeId), range);
  }

  public int availableUnits(String roomTypeId, DateRange range) {
    RoomType type = roomType(roomTypeId);
    int minFree =
        range.nightsList().stream()
            .mapToInt(night -> type.totalUnits() - availability.sold(roomTypeId, night))
            .min()
            .orElse(type.totalUnits());
    return Math.max(minFree, 0);
  }

  public Booking book(
      String guestName, String roomTypeId, DateRange range, String idempotencyKey, Instant now) {
    String existingId = bookingIdByKey.get(idempotencyKey);
    if (existingId != null) {
      return bookings.get(existingId);
    }
    RoomType type = roomType(roomTypeId);
    if (!availability.reserveRange(roomTypeId, range, type.capacity())) {
      throw new NoAvailabilityException("no availability for " + type.name() + " over " + range);
    }
    Money price = pricing.price(type, range);
    Booking booking =
        new Booking(
            UUID.randomUUID().toString(),
            guestName,
            type,
            range,
            price,
            idempotencyKey,
            now.plus(HOLD_DURATION));
    bookings.put(booking.id(), booking);
    String priorId = bookingIdByKey.putIfAbsent(idempotencyKey, booking.id());
    if (priorId != null) {
      bookings.remove(booking.id());
      availability.releaseRange(roomTypeId, range);
      return bookings.get(priorId);
    }
    return booking;
  }

  public Booking confirm(String bookingId) {
    Booking booking = require(bookingId);
    booking.confirm();
    observers.forEach(observer -> observer.onConfirmed(booking));
    return booking;
  }

  public Booking checkIn(String bookingId) {
    Booking booking = require(bookingId);
    booking.checkIn();
    return booking;
  }

  public Booking checkOut(String bookingId) {
    Booking booking = require(bookingId);
    booking.checkOut();
    return booking;
  }

  public Money cancel(String bookingId, Instant now) {
    Booking booking = require(bookingId);
    Money refund = cancellationPolicy.refund(booking, now);
    booking.cancel();
    availability.releaseRange(booking.roomType().id(), booking.range());
    return refund;
  }

  public int releaseExpiredHolds(Instant now) {
    List<Booking> expired =
        bookings.values().stream().filter(booking -> booking.isHoldExpired(now)).toList();
    expired.forEach(
        booking -> {
          booking.cancel();
          availability.releaseRange(booking.roomType().id(), booking.range());
        });
    return expired.size();
  }

  public Booking require(String bookingId) {
    Booking booking = bookings.get(bookingId);
    if (booking == null) {
      throw new BookingNotFoundException("unknown booking: " + bookingId);
    }
    return booking;
  }
}
