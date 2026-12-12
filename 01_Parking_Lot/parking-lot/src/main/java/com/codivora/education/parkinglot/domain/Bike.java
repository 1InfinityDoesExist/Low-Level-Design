package com.codivora.education.parkinglot.domain;

import java.util.List;

public final class Bike extends Vehicle {
  public Bike(String plate) {
    super(plate, VehicleType.BIKE);
  }

  @Override
  public List<SpotType> requiredSpotTypes() {
    return List.of(SpotType.COMPACT, SpotType.LARGE, SpotType.HANDICAPPED, SpotType.EV);
  }
}
