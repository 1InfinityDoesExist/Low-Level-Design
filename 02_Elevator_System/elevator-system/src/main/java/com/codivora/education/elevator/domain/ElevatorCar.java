package com.codivora.education.elevator.domain;

import java.util.List;
import java.util.NavigableSet;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.concurrent.CopyOnWriteArrayList;

public final class ElevatorCar {
  private final int id;
  private final NavigableSet<Integer> stops = new ConcurrentSkipListSet<>();
  private final List<CarObserver> observers = new CopyOnWriteArrayList<>();
  private final Door door = new Door();
  private volatile int currentFloor;
  private volatile Direction direction = Direction.IDLE;
  private volatile ElevatorState state = ElevatorState.IDLE;
  private int movesCount;

  public ElevatorCar(int id, int startFloor) {
    this.id = id;
    this.currentFloor = startFloor;
  }

  public void addObserver(CarObserver observer) {
    observers.add(observer);
  }

  public void requestStop(int floor) {
    stops.add(floor);
  }

  public void step() {
    state = state.next(this);
  }

  public boolean hasStops() {
    return !stops.isEmpty();
  }

  public boolean stopsAtCurrentFloor() {
    return stops.contains(currentFloor);
  }

  public boolean hasStopStrictlyAbove() {
    return stops.higher(currentFloor) != null;
  }

  public boolean hasStopStrictlyBelow() {
    return stops.lower(currentFloor) != null;
  }

  public ElevatorState chooseDirectionState() {
    Integer above = stops.higher(currentFloor);
    Integer below = stops.lower(currentFloor);
    if (above == null) {
      direction = Direction.DOWN;
      return ElevatorState.MOVING_DOWN;
    }
    if (below == null) {
      direction = Direction.UP;
      return ElevatorState.MOVING_UP;
    }
    if (above - currentFloor <= currentFloor - below) {
      direction = Direction.UP;
      return ElevatorState.MOVING_UP;
    }
    direction = Direction.DOWN;
    return ElevatorState.MOVING_DOWN;
  }

  public void moveUp() {
    requireDoorsClosed();
    currentFloor++;
    direction = Direction.UP;
    movesCount++;
    notifyFloor();
  }

  public void moveDown() {
    requireDoorsClosed();
    currentFloor--;
    direction = Direction.DOWN;
    movesCount++;
    notifyFloor();
  }

  public void serveCurrentFloor() {
    stops.remove(currentFloor);
    door.open();
    notifyDoors();
  }

  public void closeDoors() {
    door.close();
    notifyDoors();
    if (!hasStops()) {
      direction = Direction.IDLE;
    }
  }

  public int id() {
    return id;
  }

  public int currentFloor() {
    return currentFloor;
  }

  public Direction direction() {
    return direction;
  }

  public ElevatorState state() {
    return state;
  }

  public int movesCount() {
    return movesCount;
  }

  public List<Integer> pendingStops() {
    return List.copyOf(stops);
  }

  private void requireDoorsClosed() {
    if (door.isOpen()) {
      throw new IllegalStateException("car " + id + " cannot move with doors open");
    }
  }

  private void notifyFloor() {
    observers.forEach(observer -> observer.onFloorChanged(id, currentFloor, direction));
  }

  private void notifyDoors() {
    observers.forEach(observer -> observer.onDoorsChanged(id, currentFloor, door.state()));
  }
}
