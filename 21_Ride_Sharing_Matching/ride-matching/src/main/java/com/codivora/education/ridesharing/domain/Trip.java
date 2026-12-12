package com.codivora.education.ridesharing.domain;

import java.util.Optional;
import java.util.UUID;

public final class Trip {
  private final String id;
  private final Rider rider;
  private final Driver driver;
  private final Location pickup;
  private final Location drop;
  private TripState state;
  private Money fare;

  public Trip(Rider rider, Driver driver, Location pickup, Location drop) {
    this.id = UUID.randomUUID().toString().substring(0, 8);
    this.rider = rider;
    this.driver = driver;
    this.pickup = pickup;
    this.drop = drop;
    this.state = TripState.REQUESTED;
  }

  public String id() {
    return id;
  }

  public Rider rider() {
    return rider;
  }

  public Driver driver() {
    return driver;
  }

  public Location pickup() {
    return pickup;
  }

  public Location drop() {
    return drop;
  }

  public TripState state() {
    return state;
  }

  public double distanceKm() {
    return pickup.distanceKm(drop);
  }

  public Optional<Money> fare() {
    return Optional.ofNullable(fare);
  }

  public void assign() {
    require(TripState.REQUESTED);
    state = TripState.ASSIGNED;
  }

  public void start() {
    require(TripState.ASSIGNED);
    state = TripState.ONGOING;
  }

  public void complete(Money finalFare) {
    require(TripState.ONGOING);
    if (finalFare == null) {
      throw new IllegalArgumentException("fare required to complete a trip");
    }
    this.fare = finalFare;
    state = TripState.COMPLETED;
  }

  public void cancel() {
    if (state != TripState.REQUESTED && state != TripState.ASSIGNED) {
      throw new IllegalStateException("cannot cancel a trip in state " + state);
    }
    state = TripState.CANCELLED;
  }

  private void require(TripState expected) {
    if (state != expected) {
      throw new IllegalStateException(
          "illegal trip transition from " + state + ", expected " + expected);
    }
  }
}
