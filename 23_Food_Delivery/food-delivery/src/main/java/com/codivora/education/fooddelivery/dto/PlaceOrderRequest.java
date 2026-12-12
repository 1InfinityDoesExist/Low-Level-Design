package com.codivora.education.fooddelivery.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record PlaceOrderRequest(
    @NotBlank String customerId,
    @NotBlank String customerName,
    double customerLat,
    double customerLng,
    @NotBlank String restaurantId,
    @NotEmpty @Valid List<LineRequest> items) {}
