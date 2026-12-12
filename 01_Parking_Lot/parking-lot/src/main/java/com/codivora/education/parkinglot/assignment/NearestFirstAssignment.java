package com.codivora.education.parkinglot.assignment;

import com.codivora.education.parkinglot.domain.ParkingSpot;
import com.codivora.education.parkinglot.domain.ParkingSpotManager;
import com.codivora.education.parkinglot.domain.SpotType;
import com.codivora.education.parkinglot.domain.Vehicle;
import java.util.Optional;

public final class NearestFirstAssignment implements SpotAssignmentStrategy {
  @Override
  public Optional<ParkingSpot> findAndReserve(Vehicle vehicle, ParkingSpotManager manager) {
    return vehicle.requiredSpotTypes().stream()
        .map(type -> claim(type, vehicle, manager))
        .filter(Optional::isPresent)
        .findFirst()
        .orElse(Optional.empty());
  }

  private Optional<ParkingSpot> claim(SpotType type, Vehicle vehicle, ParkingSpotManager manager) {
    Optional<ParkingSpot> candidate = manager.pollFree(type);
    while (candidate.isPresent()) {
      ParkingSpot spot = candidate.get();
      if (spot.assign(vehicle)) {
        return Optional.of(spot);
      }
      candidate = manager.pollFree(type);
    }
    return Optional.empty();
  }
}
