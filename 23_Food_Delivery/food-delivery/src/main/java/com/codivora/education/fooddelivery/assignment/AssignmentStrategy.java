package com.codivora.education.fooddelivery.assignment;

import com.codivora.education.fooddelivery.domain.DeliveryAgent;
import com.codivora.education.fooddelivery.domain.Location;
import java.util.List;

public interface AssignmentStrategy {
  List<DeliveryAgent> rank(Location pickup, List<DeliveryAgent> candidates);

  String name();
}
