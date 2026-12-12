package com.codivora.education.fooddelivery.service;

import com.codivora.education.fooddelivery.assignment.AssignmentStrategy;
import com.codivora.education.fooddelivery.domain.DeliveryAgent;
import com.codivora.education.fooddelivery.domain.Location;
import com.codivora.education.fooddelivery.geo.GeoIndex;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public class AssignmentService {
  private final GeoIndex geoIndex;
  private volatile AssignmentStrategy strategy;

  public AssignmentService(GeoIndex geoIndex, AssignmentStrategy strategy) {
    this.geoIndex = geoIndex;
    this.strategy = strategy;
  }

  public void onlineAgent(DeliveryAgent agent) {
    agent.goOnline();
    geoIndex.add(agent);
  }

  public Optional<DeliveryAgent> assign(Location pickup) {
    List<DeliveryAgent> candidates = geoIndex.nearby(pickup);
    if (candidates.isEmpty()) {
      return Optional.empty();
    }
    for (DeliveryAgent agent : strategy.rank(pickup, candidates)) {
      if (agent.claim()) {
        geoIndex.remove(agent);
        return Optional.of(agent);
      }
    }
    return Optional.empty();
  }

  public void release(DeliveryAgent agent) {
    agent.release();
    geoIndex.add(agent);
  }

  public void setStrategy(AssignmentStrategy newStrategy) {
    this.strategy = newStrategy;
  }

  public String strategyName() {
    return strategy.name();
  }
}
