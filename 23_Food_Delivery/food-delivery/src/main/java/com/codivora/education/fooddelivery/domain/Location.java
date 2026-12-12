package com.codivora.education.fooddelivery.domain;

public record Location(double lat, double lng) {
  private static final double KM_PER_DEGREE = 111.0;

  public double distanceKm(Location other) {
    double dLat = lat - other.lat;
    double dLng = lng - other.lng;
    return Math.sqrt(dLat * dLat + dLng * dLng) * KM_PER_DEGREE;
  }
}
