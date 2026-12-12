package com.codivora.education.ridesharing.matching;

import com.codivora.education.ridesharing.domain.Driver;
import com.codivora.education.ridesharing.domain.Location;
import java.util.Comparator;
import java.util.List;

public final class NearestDriverStrategy implements MatchingStrategy {
  @Override
  public List<Driver> rank(List<Driver> candidates, Location pickup) {
    return candidates.stream()
        .sorted(Comparator.comparingDouble(driver -> driver.location().distanceKm(pickup)))
        .toList();
  }

  @Override
  public String name() {
    return "nearest-driver";
  }
}
