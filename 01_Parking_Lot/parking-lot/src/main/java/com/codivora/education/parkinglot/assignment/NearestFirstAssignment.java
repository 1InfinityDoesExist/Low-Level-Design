package com.codivora.education.parkinglot.assignment;

import com.codivora.education.parkinglot.domain.ParkingSpot;
import com.codivora.education.parkinglot.domain.ParkingSpotManager;
import com.codivora.education.parkinglot.domain.SpotType;
import com.codivora.education.parkinglot.domain.Vehicle;
import java.util.Optional;
import java.util.stream.Stream;

public final class NearestFirstAssignment implements SpotAssignmentStrategy {
  @Override
  public Optional<ParkingSpot> findAndReserve(Vehicle vehicle, ParkingSpotManager manager) {
    return vehicle.requiredSpotTypes().stream()
        .map(type -> claim(type, vehicle, manager))
        .filter(Optional::isPresent)
        .findFirst()
        .orElse(Optional.empty());
  }

  static Optional<ParkingSpot> claim(SpotType type, Vehicle vehicle, ParkingSpotManager manager) {
    return Stream.generate(() -> manager.pollFree(type))
        .takeWhile(Optional::isPresent)
        .map(Optional::get)
        .filter(spot -> spot.assign(vehicle))
        .findFirst();
  }
}
