package com.codivora.education.fooddelivery.geo;

import com.codivora.education.fooddelivery.domain.DeliveryAgent;
import com.codivora.education.fooddelivery.domain.Location;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class GridGeoIndex implements GeoIndex {
  private final double cellSize;
  private final int maxRings;
  private final Map<Long, Set<DeliveryAgent>> grid = new ConcurrentHashMap<>();

  public GridGeoIndex(double cellSize, int maxRings) {
    this.cellSize = cellSize;
    this.maxRings = maxRings;
  }

  @Override
  public void add(DeliveryAgent agent) {
    bucket(cellId(agent.location())).add(agent);
  }

  @Override
  public void remove(DeliveryAgent agent) {
    Set<DeliveryAgent> set = grid.get(cellId(agent.location()));
    if (set != null) {
      set.remove(agent);
    }
  }

  @Override
  public List<DeliveryAgent> nearby(Location location) {
    int cx = cellCoord(location.lat());
    int cy = cellCoord(location.lng());
    for (int radius = 1; radius <= maxRings; radius++) {
      List<DeliveryAgent> found = withinRadius(cx, cy, radius);
      if (!found.isEmpty()) {
        return found;
      }
    }
    return List.of();
  }

  private List<DeliveryAgent> withinRadius(int cx, int cy, int radius) {
    List<DeliveryAgent> out = new ArrayList<>();
    for (int dx = -radius; dx <= radius; dx++) {
      for (int dy = -radius; dy <= radius; dy++) {
        Set<DeliveryAgent> set = grid.get(key(cx + dx, cy + dy));
        if (set == null) {
          continue;
        }
        for (DeliveryAgent agent : set) {
          if (agent.isAvailable()) {
            out.add(agent);
          }
        }
      }
    }
    return out;
  }

  private Set<DeliveryAgent> bucket(long cell) {
    return grid.computeIfAbsent(cell, key -> ConcurrentHashMap.newKeySet());
  }

  private long cellId(Location location) {
    return key(cellCoord(location.lat()), cellCoord(location.lng()));
  }

  private int cellCoord(double value) {
    return (int) Math.floor(value / cellSize);
  }

  private long key(int x, int y) {
    return (((long) x) << 32) ^ (y & 0xffffffffL);
  }
}
