package com.codivora.education.booking.dto;

import java.time.Instant;

public record ShowSummary(
    String showId,
    String movieTitle,
    String cinema,
    String city,
    Instant startTime,
    long availableSeats) {}
