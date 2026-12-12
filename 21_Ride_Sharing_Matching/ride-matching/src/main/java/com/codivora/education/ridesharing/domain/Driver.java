package com.codivora.education.ridesharing.domain;

import java.util.concurrent.atomic.AtomicReference;

public final class Driver {
  private final String id;
  private final double rating;
  private final OfferOutcome offerDisposition;
  private final AtomicReference<DriverState> state;
  private volatile Location location;

  public Driver(String id, Location location, double rating, OfferOutcome offerDisposition) {
    if (id == null || id.isBlank()) {
      throw new IllegalArgumentException("driver id required");
    }
    if (location == null) {
      throw new IllegalArgumentException("driver location required");
    }
    this.id = id;
    this.location = location;
    this.rating = rating;
    this.offerDisposition = offerDisposition;
    this.state = new AtomicReference<>(DriverState.OFFLINE);
  }

  public String id() {
    return id;
  }

  public double rating() {
    return rating;
  }

  public Location location() {
    return location;
  }

  public DriverState state() {
    return state.get();
  }

  public boolean isAvailable() {
    return state.get() == DriverState.AVAILABLE;
  }

  public void goOnline() {
    transition(DriverState.OFFLINE, DriverState.AVAILABLE);
  }

  public void goOffline() {
    state.set(DriverState.OFFLINE);
  }

  public boolean claim() {
    return state.compareAndSet(DriverState.AVAILABLE, DriverState.OFFERED);
  }

  public void releaseOffer() {
    state.compareAndSet(DriverState.OFFERED, DriverState.AVAILABLE);
  }

  public void acceptOffer() {
    transition(DriverState.OFFERED, DriverState.EN_ROUTE);
  }

  public void startTrip() {
    transition(DriverState.EN_ROUTE, DriverState.ON_TRIP);
  }

  public void endTrip() {
    transition(DriverState.ON_TRIP, DriverState.AVAILABLE);
  }

  public void cancelEnRoute() {
    transition(DriverState.EN_ROUTE, DriverState.AVAILABLE);
  }

  public OfferOutcome respondToOffer() {
    return offerDisposition;
  }

  public void moveTo(Location newLocation) {
    this.location = newLocation;
  }

  private void transition(DriverState from, DriverState to) {
    if (!state.compareAndSet(from, to)) {
      throw new IllegalStateException("illegal driver transition " + state.get() + " -> " + to);
    }
  }
}
