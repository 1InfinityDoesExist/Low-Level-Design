package com.codivora.education.ridesharing.geo;

import com.codivora.education.ridesharing.domain.Driver;
import com.codivora.education.ridesharing.domain.Location;
import java.util.List;

public interface GeoIndex {
  void add(Driver driver);

  void remove(Driver driver);

  void move(Driver driver, Location newLocation);

  List<Driver> nearby(Location location);

  int availableCount(Location location);
}
