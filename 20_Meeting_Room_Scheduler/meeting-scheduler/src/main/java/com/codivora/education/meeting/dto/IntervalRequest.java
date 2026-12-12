package com.codivora.education.meeting.dto;

import com.codivora.education.meeting.domain.TimeInterval;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public record IntervalRequest(@NotNull LocalDateTime start, @NotNull LocalDateTime end) {
  public TimeInterval toInterval() {
    return new TimeInterval(start, end);
  }
}
