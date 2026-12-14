package com.codivora.education.parkinglot.domain;

import java.util.EnumMap;
import java.util.Map;
import java.util.Set;

public enum SpotState {
  FREE,
  RESERVED,
  OCCUPIED,
  OUT_OF_SERVICE;

  private static final Map<SpotState, Set<SpotState>> LEGAL = new EnumMap<>(SpotState.class);

  static {
    LEGAL.put(FREE, Set.of(RESERVED, OCCUPIED, OUT_OF_SERVICE));
    LEGAL.put(RESERVED, Set.of(OCCUPIED, FREE));
    LEGAL.put(OCCUPIED, Set.of(FREE));
    LEGAL.put(OUT_OF_SERVICE, Set.of(FREE));
  }

  public boolean canTransitionTo(SpotState next) {
    return LEGAL.getOrDefault(this, Set.of()).contains(next);
  }
}
