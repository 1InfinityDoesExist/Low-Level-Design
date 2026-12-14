package com.codivora.education.ridesharing.geo;

import com.codivora.education.ridesharing.domain.Driver;
import com.codivora.education.ridesharing.domain.Location;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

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
    return IntStream.rangeClosed(1, maxRings)
        .mapToObj(radius -> withinRadius(center, radius))
        .filter(found -> !found.isEmpty())
        .findFirst()
        .orElse(List.of());
  }

  @Override
  public int availableCount(Location location) {
    return withinRadius(cellOf(location), 1).size();
  }

  private List<Driver> withinRadius(CellId center, int radius) {
    return IntStream.rangeClosed(-radius, radius)
        .boxed()
        .flatMap(
            dx ->
                IntStream.rangeClosed(-radius, radius)
                    .mapToObj(dy -> grid.get(new CellId(center.x() + dx, center.y() + dy))))
        .filter(Objects::nonNull)
        .flatMap(Set::stream)
        .filter(Driver::isAvailable)
        .collect(Collectors.toCollection(ArrayList::new));
  }

  private Set<Driver> bucket(CellId cell) {
    return grid.computeIfAbsent(cell, key -> ConcurrentHashMap.newKeySet());
  }

  private CellId cellOf(Location location) {
    return CellId.of(location, cellSize);
  }
}
