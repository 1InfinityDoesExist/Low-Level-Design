package com.codivora.education.ridesharing.matching;

import com.codivora.education.ridesharing.domain.Driver;
import com.codivora.education.ridesharing.domain.Location;
import java.util.List;

public interface MatchingStrategy {
  List<Driver> rank(List<Driver> candidates, Location pickup);

  String name();
}
