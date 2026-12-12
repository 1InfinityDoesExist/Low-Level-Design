package com.codivora.education.parkinglot.domain;

import java.util.List;

public final class Car extends Vehicle {
  public Car(String plate) {
    super(plate, VehicleType.CAR);
  }

  @Override
  public List<SpotType> requiredSpotTypes() {
    return List.of(SpotType.COMPACT, SpotType.LARGE, SpotType.EV);
  }
}
