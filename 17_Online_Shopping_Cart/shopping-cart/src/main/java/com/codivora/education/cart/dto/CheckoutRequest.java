package com.codivora.education.cart.dto;

import jakarta.validation.constraints.NotBlank;

public record CheckoutRequest(@NotBlank String idempotencyKey) {}
