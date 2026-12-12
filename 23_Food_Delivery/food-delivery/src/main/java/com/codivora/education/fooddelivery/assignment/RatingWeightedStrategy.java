package com.codivora.education.fooddelivery.assignment;

import com.codivora.education.fooddelivery.domain.DeliveryAgent;
import com.codivora.education.fooddelivery.domain.Location;
import java.util.Comparator;
import java.util.List;

public final class RatingWeightedStrategy implements AssignmentStrategy {
  @Override
  public List<DeliveryAgent> rank(Location pickup, List<DeliveryAgent> candidates) {
    return candidates.stream()
        .sorted(Comparator.comparingDouble(DeliveryAgent::rating).reversed())
        .toList();
  }

  @Override
  public String name() {
    return "rating-weighted";
  }
}
