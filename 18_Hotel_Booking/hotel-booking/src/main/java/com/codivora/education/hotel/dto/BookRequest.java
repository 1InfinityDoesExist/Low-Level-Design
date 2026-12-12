package com.codivora.education.hotel.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record BookRequest(
    @NotBlank String guestName,
    @NotBlank String roomTypeId,
    @NotNull LocalDate checkIn,
    @NotNull LocalDate checkOut,
    @NotBlank String idempotencyKey) {}
