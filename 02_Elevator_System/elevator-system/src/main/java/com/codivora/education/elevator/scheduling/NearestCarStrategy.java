package com.codivora.education.elevator.scheduling;

import com.codivora.education.elevator.domain.Direction;
import com.codivora.education.elevator.domain.ElevatorCar;
import com.codivora.education.elevator.domain.HallCall;
import java.util.Comparator;
import java.util.List;

public final class NearestCarStrategy implements SchedulingStrategy {
  private static final int WRONG_WAY_PENALTY = 1000;

  @Override
  public ElevatorCar pickCar(HallCall call, List<ElevatorCar> cars) {
    return cars.stream().min(Comparator.comparingInt(car -> cost(car, call))).orElse(null);
  }

  public int cost(ElevatorCar car, HallCall call) {
    int distance = Math.abs(car.currentFloor() - call.floor());
    int base = rawCost(car, call, distance);
    return Math.max(0, base - call.ageTicks());
  }

  private int rawCost(ElevatorCar car, HallCall call, int distance) {
    if (car.direction() == Direction.IDLE) {
      return distance;
    }
    if (car.direction() == Direction.UP
        && call.direction() == Direction.UP
        && car.currentFloor() <= call.floor()) {
      return distance;
    }
    if (car.direction() == Direction.DOWN
        && call.direction() == Direction.DOWN
        && car.currentFloor() >= call.floor()) {
      return distance;
    }
    return distance + WRONG_WAY_PENALTY;
  }
}
