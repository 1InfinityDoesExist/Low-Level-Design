package com.codivora.education.parkinglot.factory;

import com.codivora.education.parkinglot.domain.Bike;
import com.codivora.education.parkinglot.domain.Car;
import com.codivora.education.parkinglot.domain.Truck;
import com.codivora.education.parkinglot.domain.Vehicle;
import com.codivora.education.parkinglot.domain.VehicleType;

public final class VehicleFactory {
  private VehicleFactory() {}

  public static Vehicle create(VehicleType type, String plate) {
    return switch (type) {
      case BIKE -> new Bike(plate);
      case CAR -> new Car(plate);
      case TRUCK -> new Truck(plate);
    };
  }
}
