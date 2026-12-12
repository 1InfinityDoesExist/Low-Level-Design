package com.codivora.education.booking.repository;

import com.codivora.education.booking.domain.Booking;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

@Repository
public class BookingRepository {
  private final ConcurrentHashMap<String, Booking> byId = new ConcurrentHashMap<>();
  private final ConcurrentHashMap<String, String> byIdempotencyKey = new ConcurrentHashMap<>();

  public Optional<Booking> putIfAbsentByKey(Booking booking) {
    String existingId = byIdempotencyKey.putIfAbsent(booking.idempotencyKey(), booking.id());
    if (existingId != null) {
      return Optional.of(byId.get(existingId));
    }
    byId.put(booking.id(), booking);
    return Optional.empty();
  }

  public Optional<Booking> findById(String bookingId) {
    return Optional.ofNullable(byId.get(bookingId));
  }

  public Optional<Booking> findByIdempotencyKey(String key) {
    return Optional.ofNullable(byIdempotencyKey.get(key)).map(byId::get);
  }
}
