package com.codivora.education.ridesharing.pricing;

public final class SurgeCalculator {
  private final double cap;

  public SurgeCalculator(double cap) {
    if (cap < 1.0) {
      throw new IllegalArgumentException("surge cap must be at least 1.0");
    }
    this.cap = cap;
  }

  public double multiplier(int openRequests, int availableDrivers) {
    if (availableDrivers <= 0) {
      return cap;
    }
    double ratio = (double) openRequests / availableDrivers;
    double surge = 1.0 + Math.max(0.0, ratio - 1.0) * 0.5;
    return Math.min(surge, cap);
  }
}
