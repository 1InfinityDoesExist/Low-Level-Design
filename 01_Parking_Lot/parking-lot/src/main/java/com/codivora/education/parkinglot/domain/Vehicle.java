package com.codivora.education.parkinglot.domain;

import java.util.List;

public abstract class Vehicle {
  private final String plate;
  private final VehicleType type;

  protected Vehicle(String plate, VehicleType type) {
    if (plate == null || plate.isBlank()) {
      throw new IllegalArgumentException("plate must not be blank");
    }
    this.plate = plate;
    this.type = type;
  }

  public String plate() {
    return plate;
  }

  public VehicleType type() {
    return type;
  }

  public abstract List<SpotType> requiredSpotTypes();
}
