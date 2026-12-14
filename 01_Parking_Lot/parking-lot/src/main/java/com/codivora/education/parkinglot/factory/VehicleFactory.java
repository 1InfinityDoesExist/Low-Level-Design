package com.codivora.education.parkinglot.factory;

import com.codivora.education.parkinglot.domain.Bike;
import com.codivora.education.parkinglot.domain.Car;
import com.codivora.education.parkinglot.domain.Truck;
import com.codivora.education.parkinglot.domain.Vehicle;
import com.codivora.education.parkinglot.domain.VehicleType;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Function;

public final class VehicleFactory {
  private static final Map<VehicleType, Function<String, Vehicle>> CREATORS =
      new EnumMap<>(VehicleType.class);

  static {
    CREATORS.put(VehicleType.BIKE, Bike::new);
    CREATORS.put(VehicleType.CAR, Car::new);
    CREATORS.put(VehicleType.TRUCK, Truck::new);
  }

  private VehicleFactory() {}

  public static Vehicle create(VehicleType type, String plate) {
    return CREATORS.get(type).apply(plate);
  }
}
