package com.codivora.education.parkinglot.observer;

import com.codivora.education.parkinglot.domain.SpotType;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

public final class DisplayBoard implements SpotObserver {
  private final Map<SpotType, AtomicInteger> freeCounts = new EnumMap<>(SpotType.class);

  public DisplayBoard() {
    Arrays.stream(SpotType.values()).forEach(type -> freeCounts.put(type, new AtomicInteger()));
  }

  public void register(SpotType type) {
    freeCounts.get(type).incrementAndGet();
  }

  @Override
  public void onChange(String spotId, SpotType type, SpotEvent event) {
    switch (event) {
      case ASSIGNED, OUT_OF_SERVICE -> freeCounts.get(type).decrementAndGet();
      case RELEASED, RESTORED -> freeCounts.get(type).incrementAndGet();
    }
  }

  public int freeCount(SpotType type) {
    return freeCounts.get(type).get();
  }

  public String snapshot() {
    return Arrays.stream(SpotType.values())
        .map(type -> type + "=" + freeCount(type) + " ")
        .collect(Collectors.joining("", "free[", "]"));
  }
}
