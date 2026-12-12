package com.codivora.education.library.web.dto;

import jakarta.validation.constraints.NotBlank;

public record CheckoutRequest(@NotBlank String memberId, @NotBlank String isbn) {}
