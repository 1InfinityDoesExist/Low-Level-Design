package com.codivora.education.cart.dto;

import com.codivora.education.cart.domain.Region;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateCartRequest(@NotBlank String ownerId, @NotNull Region region) {}
