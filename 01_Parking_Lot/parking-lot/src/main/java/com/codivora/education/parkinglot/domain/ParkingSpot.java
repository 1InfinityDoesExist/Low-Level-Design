package com.codivora.education.parkinglot.domain;

import com.codivora.education.parkinglot.observer.SpotEvent;
import com.codivora.education.parkinglot.observer.SpotObserver;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicReference;

public class ParkingSpot implements Comparable<ParkingSpot> {
  private final String id;
  private final SpotType type;
  private final int distanceToGate;
  private final AtomicReference<SpotState> state = new AtomicReference<>(SpotState.FREE);
  private final List<SpotObserver> observers = new CopyOnWriteArrayList<>();
  private volatile Vehicle occupiedBy;

  public ParkingSpot(String id, SpotType type, int distanceToGate) {
    if (id == null || id.isBlank()) {
      throw new IllegalArgumentException("spot id must not be blank");
    }
    if (distanceToGate < 0) {
      throw new IllegalArgumentException("distance must not be negative");
    }
    this.id = id;
    this.type = type;
    this.distanceToGate = distanceToGate;
  }

  public void addObserver(SpotObserver observer) {
    observers.add(observer);
  }

  public boolean assign(Vehicle vehicle) {
    if (!state.compareAndSet(SpotState.FREE, SpotState.OCCUPIED)) {
      return false;
    }
    occupiedBy = vehicle;
    notifyObservers(SpotEvent.ASSIGNED);
    return true;
  }

  public boolean release() {
    if (!state.compareAndSet(SpotState.OCCUPIED, SpotState.FREE)) {
      return false;
    }
    occupiedBy = null;
    notifyObservers(SpotEvent.RELEASED);
    return true;
  }

  public boolean takeOffline() {
    if (!state.compareAndSet(SpotState.FREE, SpotState.OUT_OF_SERVICE)) {
      return false;
    }
    notifyObservers(SpotEvent.OUT_OF_SERVICE);
    return true;
  }

  public boolean restore() {
    if (!state.compareAndSet(SpotState.OUT_OF_SERVICE, SpotState.FREE)) {
      return false;
    }
    notifyObservers(SpotEvent.RESTORED);
    return true;
  }

  public boolean isFree() {
    return state.get() == SpotState.FREE;
  }

  public SpotState state() {
    return state.get();
  }

  public String id() {
    return id;
  }

  public SpotType type() {
    return type;
  }

  public int distanceToGate() {
    return distanceToGate;
  }

  public Optional<Vehicle> occupiedBy() {
    return Optional.ofNullable(occupiedBy);
  }

  @Override
  public int compareTo(ParkingSpot other) {
    return Integer.compare(distanceToGate, other.distanceToGate);
  }

  private void notifyObservers(SpotEvent event) {
    observers.forEach(observer -> observer.onChange(id, type, event));
  }
}
