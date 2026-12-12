package com.codivora.education.parkinglot.assignment;

import com.codivora.education.parkinglot.domain.ParkingSpot;
import com.codivora.education.parkinglot.domain.ParkingSpotManager;
import com.codivora.education.parkinglot.domain.Vehicle;
import java.util.Optional;

public interface SpotAssignmentStrategy {
  Optional<ParkingSpot> findAndReserve(Vehicle vehicle, ParkingSpotManager manager);
}
