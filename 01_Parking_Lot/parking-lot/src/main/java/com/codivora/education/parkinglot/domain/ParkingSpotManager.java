package com.codivora.education.parkinglot.domain;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Queue;
import java.util.concurrent.PriorityBlockingQueue;

public final class ParkingSpotManager {
  private final Map<SpotType, Queue<ParkingSpot>> freeByType = new EnumMap<>(SpotType.class);

  public ParkingSpotManager(List<ParkingFloor> floors) {
    Arrays.stream(SpotType.values())
        .forEach(type -> freeByType.put(type, new PriorityBlockingQueue<>()));
    floors.stream()
        .flatMap(floor -> floor.spots().stream())
        .forEach(spot -> freeByType.get(spot.type()).offer(spot));
  }

  public Optional<ParkingSpot> pollFree(SpotType type) {
    return Optional.ofNullable(freeByType.get(type).poll());
  }

  public void pushBack(ParkingSpot spot) {
    freeByType.get(spot.type()).offer(spot);
  }

  public int freeCount(SpotType type) {
    return freeByType.get(type).size();
  }
}
