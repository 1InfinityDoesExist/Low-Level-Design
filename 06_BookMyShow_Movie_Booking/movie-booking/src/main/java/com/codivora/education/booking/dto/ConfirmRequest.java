package com.codivora.education.booking.dto;

import com.codivora.education.booking.domain.PaymentMode;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ConfirmRequest(@NotBlank String bookingId, @NotNull PaymentMode mode) {}
