package com.codivora.education.elevator.domain;

import java.util.ArrayList;
import java.util.List;

public final class Display implements CarObserver {
  private final List<String> log = new ArrayList<>();

  @Override
  public void onFloorChanged(int carId, int floor, Direction direction) {
    log.add("car " + carId + " -> floor " + floor + " (" + direction + ")");
  }

  @Override
  public void onDoorsChanged(int carId, int floor, DoorState doorState) {
    log.add("car " + carId + " @ floor " + floor + " doors " + doorState);
  }

  public List<String> log() {
    return List.copyOf(log);
  }
}
