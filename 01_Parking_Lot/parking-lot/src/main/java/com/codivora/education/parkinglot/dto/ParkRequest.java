package com.codivora.education.parkinglot.dto;

import com.codivora.education.parkinglot.domain.VehicleType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ParkRequest(@NotNull VehicleType vehicleType, @NotBlank String plate) {}
