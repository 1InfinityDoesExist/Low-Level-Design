package com.codivora.education.ridesharing.geo;

import com.codivora.education.ridesharing.domain.Driver;
import com.codivora.education.ridesharing.domain.Location;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class GridGeoIndex implements GeoIndex {
  private final double cellSize;
  private final int maxRings;
  private final Map<CellId, Set<Driver>> grid = new ConcurrentHashMap<>();

  public GridGeoIndex(double cellSize, int maxRings) {
    if (cellSize <= 0) {
      throw new IllegalArgumentException("cell size must be positive");
    }
    this.cellSize = cellSize;
    this.maxRings = maxRings;
  }

  @Override
  public void add(Driver driver) {
    bucket(cellOf(driver.location())).add(driver);
  }

  @Override
  public void remove(Driver driver) {
    Set<Driver> set = grid.get(cellOf(driver.location()));
    if (set != null) {
      set.remove(driver);
    }
  }

  @Override
  public void move(Driver driver, Location newLocation) {
    CellId oldCell = cellOf(driver.location());
    CellId newCell = cellOf(newLocation);
    if (oldCell.equals(newCell)) {
      driver.moveTo(newLocation);
      return;
    }
    remove(driver);
    driver.moveTo(newLocation);
    add(driver);
  }

  @Override
  public List<Driver> nearby(Location location) {
    CellId center = cellOf(location);
    for (int radius = 1; radius <= maxRings; radius++) {
      List<Driver> found = withinRadius(center, radius);
      if (!found.isEmpty()) {
        return found;
      }
    }
    return List.of();
  }

  @Override
  public int availableCount(Location location) {
    return withinRadius(cellOf(location), 1).size();
  }

  private List<Driver> withinRadius(CellId center, int radius) {
    List<Driver> out = new ArrayList<>();
    for (int dx = -radius; dx <= radius; dx++) {
      for (int dy = -radius; dy <= radius; dy++) {
        Set<Driver> set = grid.get(new CellId(center.x() + dx, center.y() + dy));
        if (set == null) {
          continue;
        }
        for (Driver driver : set) {
          if (driver.isAvailable()) {
            out.add(driver);
          }
        }
      }
    }
    return out;
  }

  private Set<Driver> bucket(CellId cell) {
    return grid.computeIfAbsent(cell, key -> ConcurrentHashMap.newKeySet());
  }

  private CellId cellOf(Location location) {
    return CellId.of(location, cellSize);
  }
}
