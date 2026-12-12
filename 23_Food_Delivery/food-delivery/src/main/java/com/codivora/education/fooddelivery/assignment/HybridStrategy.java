package com.codivora.education.fooddelivery.assignment;

import com.codivora.education.fooddelivery.domain.DeliveryAgent;
import com.codivora.education.fooddelivery.domain.Location;
import java.util.Comparator;
import java.util.List;

public final class HybridStrategy implements AssignmentStrategy {
  private final double distanceWeight;
  private final double ratingWeight;
  private final double idleWeight;

  public HybridStrategy(double distanceWeight, double ratingWeight, double idleWeight) {
    this.distanceWeight = distanceWeight;
    this.ratingWeight = ratingWeight;
    this.idleWeight = idleWeight;
  }

  @Override
  public List<DeliveryAgent> rank(Location pickup, List<DeliveryAgent> candidates) {
    return candidates.stream()
        .sorted(
            Comparator.comparingDouble((DeliveryAgent agent) -> score(pickup, agent)).reversed())
        .toList();
  }

  private double score(Location pickup, DeliveryAgent agent) {
    double distanceKm = Math.max(0.1, agent.location().distanceKm(pickup));
    double idleMinutes = agent.idleMillis() / 60000.0;
    return distanceWeight / distanceKm + ratingWeight * agent.rating() + idleWeight * idleMinutes;
  }

  @Override
  public String name() {
    return "hybrid-score";
  }
}
