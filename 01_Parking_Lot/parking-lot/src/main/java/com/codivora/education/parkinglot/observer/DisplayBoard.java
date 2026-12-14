package com.codivora.education.parkinglot.observer;

import com.codivora.education.parkinglot.domain.SpotType;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

public final class DisplayBoard implements SpotObserver {
  private static final Map<SpotEvent, Integer> FREE_DELTA = new EnumMap<>(SpotEvent.class);

  static {
    FREE_DELTA.put(SpotEvent.ASSIGNED, -1);
    FREE_DELTA.put(SpotEvent.OUT_OF_SERVICE, -1);
    FREE_DELTA.put(SpotEvent.RELEASED, 1);
    FREE_DELTA.put(SpotEvent.RESTORED, 1);
  }

  private final Map<SpotType, AtomicInteger> freeCounts = new EnumMap<>(SpotType.class);

  public DisplayBoard() {
    Arrays.stream(SpotType.values()).forEach(type -> freeCounts.put(type, new AtomicInteger()));
  }

  public void register(SpotType type) {
    freeCounts.get(type).incrementAndGet();
  }

  @Override
  public void onChange(String spotId, SpotType type, SpotEvent event) {
    freeCounts.get(type).addAndGet(FREE_DELTA.get(event));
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
