package com.codivora.education.elevator.domain;

import com.codivora.education.elevator.scheduling.SchedulingStrategy;
import java.util.List;
import java.util.stream.IntStream;

public final class ElevatorSystem {
  private final List<ElevatorCar> cars;
  private final ElevatorController controller;

  public ElevatorSystem(int carCount, int startFloor, SchedulingStrategy strategy) {
    this.cars =
        IntStream.rangeClosed(1, carCount).mapToObj(id -> new ElevatorCar(id, startFloor)).toList();
    this.controller = new ElevatorController(this.cars, strategy);
  }

  public void pressHallButton(int floor, Direction direction) {
    controller.submitHallCall(new HallCall(floor, direction));
  }

  public void pressCarButton(int carId, int targetFloor) {
    controller.submitCarCall(new CarCall(carId, targetFloor));
  }

  public ElevatorController controller() {
    return controller;
  }

  public List<ElevatorCar> cars() {
    return cars;
  }
}
