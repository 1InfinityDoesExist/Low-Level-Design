package com.codivora.education.elevator.domain;

public interface CarObserver {
  void onFloorChanged(int carId, int floor, Direction direction);

  void onDoorsChanged(int carId, int floor, DoorState doorState);
}
