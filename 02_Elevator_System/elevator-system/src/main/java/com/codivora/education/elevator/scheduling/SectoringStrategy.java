package com.codivora.education.elevator.scheduling;

import com.codivora.education.elevator.domain.ElevatorCar;
import com.codivora.education.elevator.domain.HallCall;
import java.util.List;

public final class SectoringStrategy implements SchedulingStrategy {
  private final int floorsPerZone;

  public SectoringStrategy(int floorsPerZone) {
    if (floorsPerZone <= 0) {
      throw new IllegalArgumentException("floorsPerZone must be positive");
    }
    this.floorsPerZone = floorsPerZone;
  }

  @Override
  public ElevatorCar pickCar(HallCall call, List<ElevatorCar> cars) {
    int zone = call.floor() / floorsPerZone;
    ElevatorCar zoned = cars.get(Math.min(zone, cars.size() - 1));
    return zoned;
  }
}
