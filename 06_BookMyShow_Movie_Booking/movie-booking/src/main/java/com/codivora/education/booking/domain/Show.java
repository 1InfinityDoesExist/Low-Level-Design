package com.codivora.education.booking.domain;

import com.codivora.education.booking.pricing.PricingStrategy;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class Show {
  private final String id;
  private final Movie movie;
  private final Screen screen;
  private final Instant startTime;
  private final Map<String, ShowSeat> showSeats;

  public Show(String id, Movie movie, Screen screen, Instant startTime, PricingStrategy pricing) {
    if (id == null || id.isBlank()) {
      throw new IllegalArgumentException("show id must not be blank");
    }
    this.id = id;
    this.movie = movie;
    this.screen = screen;
    this.startTime = startTime;
    this.showSeats = new LinkedHashMap<>();
    screen
        .seats()
        .forEach(
            seat ->
                showSeats.put(
                    seat.id(), new ShowSeat(id, seat, pricing.price(seat.seatType(), startTime))));
  }

  public String id() {
    return id;
  }

  public Movie movie() {
    return movie;
  }

  public Screen screen() {
    return screen;
  }

  public Instant startTime() {
    return startTime;
  }

  public Optional<ShowSeat> showSeat(String seatId) {
    return Optional.ofNullable(showSeats.get(seatId));
  }

  public List<ShowSeat> showSeats() {
    return List.copyOf(showSeats.values());
  }
}
