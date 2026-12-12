package com.codivora.education.parkinglot.assignment;

import com.codivora.education.parkinglot.domain.ParkingSpot;
import com.codivora.education.parkinglot.domain.ParkingSpotManager;
import com.codivora.education.parkinglot.domain.SpotType;
import com.codivora.education.parkinglot.domain.Vehicle;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class EvSpotAwareAssignment implements SpotAssignmentStrategy {
  @Override
  public Optional<ParkingSpot> findAndReserve(Vehicle vehicle, ParkingSpotManager manager) {
    for (SpotType type : protectEvSpotsLast(vehicle.requiredSpotTypes())) {
      Optional<ParkingSpot> spot = manager.pollFree(type);
      while (spot.isPresent()) {
        if (spot.get().assign(vehicle)) {
          return spot;
        }
        spot = manager.pollFree(type);
      }
    }
    return Optional.empty();
  }

  private List<SpotType> protectEvSpotsLast(List<SpotType> requested) {
    List<SpotType> ordered = new ArrayList<>(requested);
    if (ordered.remove(SpotType.EV)) {
      ordered.add(SpotType.EV);
    }
    return ordered;
  }
}
