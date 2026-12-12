package com.codivora.education.meeting.domain;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Objects;

public record TimeInterval(LocalDateTime start, LocalDateTime end) {
  public TimeInterval {
    Objects.requireNonNull(start, "start");
    Objects.requireNonNull(end, "end");
    if (!end.isAfter(start)) {
      throw new IllegalArgumentException("end must be after start: " + start + " -> " + end);
    }
  }

  public boolean overlaps(TimeInterval other) {
    return start.isBefore(other.end) && other.start.isBefore(end);
  }

  public Duration duration() {
    return Duration.between(start, end);
  }

  @Override
  public String toString() {
    return "[" + start + ", " + end + ")";
  }
}
