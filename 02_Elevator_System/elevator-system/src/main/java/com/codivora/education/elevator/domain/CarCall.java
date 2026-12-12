package com.codivora.education.elevator.domain;

public final class CarCall extends Request {
  private final int carId;

  public CarCall(int carId, int targetFloor) {
    super(targetFloor);
    this.carId = carId;
  }

  public int carId() {
    return carId;
  }

  @Override
  public String toString() {
    return "CarCall(car " + carId + " -> " + floor() + ")";
  }
}
