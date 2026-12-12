package com.codivora.education.fooddelivery.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record LineRequest(@NotBlank String itemId, @Positive int quantity) {}
