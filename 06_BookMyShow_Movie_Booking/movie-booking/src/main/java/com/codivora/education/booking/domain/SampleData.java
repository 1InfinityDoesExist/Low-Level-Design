package com.codivora.education.booking.domain;

import com.codivora.education.booking.pricing.PricingStrategy;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

public final class SampleData {
  public static final String SHOW_ID = "show-dune-sat-1930";
  public static final Instant SHOW_START = Instant.parse("2026-08-01T14:00:00Z");

  private SampleData() {}

  public static ScheduledShow mumbaiDuneShow(PricingStrategy pricing) {
    List<Seat> seats = new ArrayList<>();
    addRow(seats, "A", 3, SeatType.REGULAR);
    addRow(seats, "B", 3, SeatType.PREMIUM);
    addRow(seats, "C", 2, SeatType.RECLINER);
    Screen screen = new Screen("audi-3", "Audi 3", seats);
    Cinema cinema = new Cinema("pvr-phoenix", "PVR Phoenix", "Mumbai", List.of(screen));
    Movie movie = new Movie("dune-2", "Dune 2", 166, "English");
    Show show = new Show(SHOW_ID, movie, screen, SHOW_START, pricing);
    return new ScheduledShow(cinema, show);
  }

  private static void addRow(List<Seat> seats, String row, int count, SeatType type) {
    IntStream.rangeClosed(1, count).forEach(col -> seats.add(new Seat(row + col, row, col, type)));
  }
}
