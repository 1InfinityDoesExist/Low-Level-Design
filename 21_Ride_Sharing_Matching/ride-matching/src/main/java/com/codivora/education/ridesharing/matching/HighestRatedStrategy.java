package com.codivora.education.ridesharing.matching;

import com.codivora.education.ridesharing.domain.Driver;
import com.codivora.education.ridesharing.domain.Location;
import java.util.Comparator;
import java.util.List;

public final class HighestRatedStrategy implements MatchingStrategy {
  @Override
  public List<Driver> rank(List<Driver> candidates, Location pickup) {
    return candidates.stream()
        .sorted(Comparator.comparingDouble(Driver::rating).reversed())
        .toList();
  }

  @Override
  public String name() {
    return "highest-rated";
  }
}
