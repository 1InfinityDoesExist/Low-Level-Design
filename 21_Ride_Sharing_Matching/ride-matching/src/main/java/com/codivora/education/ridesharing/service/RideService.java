package com.codivora.education.ridesharing.service;

import com.codivora.education.ridesharing.domain.Driver;
import com.codivora.education.ridesharing.domain.Location;
import com.codivora.education.ridesharing.domain.Money;
import com.codivora.education.ridesharing.domain.Rider;
import com.codivora.education.ridesharing.domain.Trip;
import com.codivora.education.ridesharing.exception.NoDriverAvailableException;
import com.codivora.education.ridesharing.observer.TripEvent;
import com.codivora.education.ridesharing.observer.TripObserver;
import com.codivora.education.ridesharing.pricing.PricingStrategy;
import java.util.ArrayList;
import java.util.List;

public final class RideService {
  private final MatchingService matchingService;
  private final PricingStrategy pricingStrategy;
  private final List<TripObserver> observers = new ArrayList<>();

  public RideService(MatchingService matchingService, PricingStrategy pricingStrategy) {
    this.matchingService = matchingService;
    this.pricingStrategy = pricingStrategy;
  }

  public void addObserver(TripObserver observer) {
    observers.add(observer);
  }

  public MatchingService matching() {
    return matchingService;
  }

  public MatchOutcome requestRide(Rider rider, Location drop) {
    MatchOutcome outcome = matchingService.match(rider, drop);
    outcome
        .trip()
        .ifPresent(
            trip ->
                publish(
                    new TripEvent(
                        trip.id(), trip.state(), "driver " + trip.driver().id() + " accepted")));
    return outcome;
  }

  public Trip requireRide(Rider rider, Location drop) {
    return requestRide(rider, drop)
        .trip()
        .orElseThrow(() -> new NoDriverAvailableException("no driver accepted near " + rider.id()));
  }

  public void startTrip(Trip trip) {
    trip.driver().startTrip();
    trip.start();
    publish(new TripEvent(trip.id(), trip.state(), "pickup done, ride started"));
  }

  public Money completeTrip(Trip trip, double durationMinutes, double surgeMultiplier) {
    Driver driver = trip.driver();
    driver.endTrip();
    matchingService.markAvailable(driver);
    Money fare = pricingStrategy.quote(trip.distanceKm(), durationMinutes, surgeMultiplier);
    trip.complete(fare);
    publish(new TripEvent(trip.id(), trip.state(), "fare " + fare));
    return fare;
  }

  public void cancelTrip(Trip trip) {
    trip.driver().cancelEnRoute();
    matchingService.markAvailable(trip.driver());
    trip.cancel();
    publish(new TripEvent(trip.id(), trip.state(), "rider cancelled"));
  }

  private void publish(TripEvent event) {
    observers.forEach(observer -> observer.onTripEvent(event));
  }
}
