package com.codivora.education.ridesharing.geo;

import com.codivora.education.ridesharing.domain.Location;

public record CellId(int x, int y) {
  public static CellId of(Location location, double cellSize) {
    int x = (int) Math.floor(location.lat() / cellSize);
    int y = (int) Math.floor(location.lng() / cellSize);
    return new CellId(x, y);
  }
}
