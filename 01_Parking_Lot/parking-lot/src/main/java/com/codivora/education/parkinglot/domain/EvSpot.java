package com.codivora.education.parkinglot.domain;

public final class EvSpot extends ParkingSpot {
  public EvSpot(String id, int distanceToGate) {
    super(id, SpotType.EV, distanceToGate);
  }

  public String charge(Vehicle vehicle, int kilowattHours) {
    if (kilowattHours <= 0) {
      throw new IllegalArgumentException("kWh must be positive");
    }
    return "charged " + vehicle.plate() + " for " + kilowattHours + " kWh at " + id();
  }
}
