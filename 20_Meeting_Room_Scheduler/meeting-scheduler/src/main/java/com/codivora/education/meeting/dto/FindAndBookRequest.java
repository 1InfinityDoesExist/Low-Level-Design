package com.codivora.education.meeting.dto;

import com.codivora.education.meeting.domain.Feature;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDateTime;
import java.util.Set;

public record FindAndBookRequest(
    @NotBlank String organizer,
    @NotNull LocalDateTime start,
    @NotNull LocalDateTime end,
    @Positive int capacity,
    Set<Feature> features) {
  public FindAndBookRequest {
    features = features == null ? Set.of() : Set.copyOf(features);
  }
}
