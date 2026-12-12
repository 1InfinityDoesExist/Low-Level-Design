package com.codivora.education.parkinglot.domain;

import java.util.List;

public final class Truck extends Vehicle {
  public Truck(String plate) {
    super(plate, VehicleType.TRUCK);
  }

  @Override
  public List<SpotType> requiredSpotTypes() {
    return List.of(SpotType.LARGE);
  }
}
