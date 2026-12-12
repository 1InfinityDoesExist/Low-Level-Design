package com.codivora.education.cart.dto;

import jakarta.validation.constraints.PositiveOrZero;

public record UpdateQtyRequest(@PositiveOrZero int quantity) {}
