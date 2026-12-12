package com.codivora.education.fooddelivery.geo;

import com.codivora.education.fooddelivery.domain.DeliveryAgent;
import com.codivora.education.fooddelivery.domain.Location;
import java.util.List;

public interface GeoIndex {
  void add(DeliveryAgent agent);

  void remove(DeliveryAgent agent);

  List<DeliveryAgent> nearby(Location location);
}
