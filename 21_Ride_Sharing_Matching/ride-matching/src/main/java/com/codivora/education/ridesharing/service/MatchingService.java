package com.codivora.education.ridesharing.service;

import com.codivora.education.ridesharing.dispatch.DispatchResult;
import com.codivora.education.ridesharing.dispatch.DispatchStrategy;
import com.codivora.education.ridesharing.domain.Driver;
import com.codivora.education.ridesharing.domain.Location;
import com.codivora.education.ridesharing.domain.Rider;
import com.codivora.education.ridesharing.domain.Trip;
import com.codivora.education.ridesharing.geo.GeoIndex;
import com.codivora.education.ridesharing.matching.MatchingStrategy;
import java.util.List;
import java.util.Optional;

public final class MatchingService {
  private final GeoIndex geoIndex;
  private final MatchingStrategy matchingStrategy;
  private final DispatchStrategy dispatchStrategy;

  public MatchingService(
      GeoIndex geoIndex, MatchingStrategy matchingStrategy, DispatchStrategy dispatchStrategy) {
    this.geoIndex = geoIndex;
    this.matchingStrategy = matchingStrategy;
    this.dispatchStrategy = dispatchStrategy;
  }

  public void onlineDriver(Driver driver) {
    driver.goOnline();
    geoIndex.add(driver);
  }

  public void markAvailable(Driver driver) {
    geoIndex.add(driver);
  }

  public int availableCount(Location location) {
    return geoIndex.availableCount(location);
  }

  public MatchOutcome match(Rider rider, Location drop) {
    List<Driver> candidates = geoIndex.nearby(rider.location());
    if (candidates.isEmpty()) {
      return new MatchOutcome(Optional.empty(), 0, List.of());
    }
    List<Driver> ranked = matchingStrategy.rank(candidates, rider.location());
    DispatchResult dispatch = dispatchStrategy.offer(ranked);
    if (dispatch.assigned().isEmpty()) {
      return new MatchOutcome(Optional.empty(), candidates.size(), dispatch.attempts());
    }
    Driver driver = dispatch.assigned().get();
    geoIndex.remove(driver);
    Trip trip = new Trip(rider, driver, rider.location(), drop);
    trip.assign();
    return new MatchOutcome(Optional.of(trip), candidates.size(), dispatch.attempts());
  }

  public String matchingName() {
    return matchingStrategy.name();
  }

  public String dispatchName() {
    return dispatchStrategy.name();
  }
}
