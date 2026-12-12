package com.codivora.education.booking.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record HoldRequest(
    @NotBlank String showId,
    @NotEmpty List<String> seatIds,
    @NotBlank String userId,
    @NotBlank String idempotencyKey) {}
