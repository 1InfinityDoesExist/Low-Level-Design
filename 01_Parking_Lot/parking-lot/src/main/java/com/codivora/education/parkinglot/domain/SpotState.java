package com.codivora.education.parkinglot.domain;

import java.util.Set;

public enum SpotState {
  FREE,
  RESERVED,
  OCCUPIED,
  OUT_OF_SERVICE;

  private static final java.util.Map<SpotState, Set<SpotState>> LEGAL =
      java.util.Map.of(
          FREE, Set.of(RESERVED, OCCUPIED, OUT_OF_SERVICE),
          RESERVED, Set.of(OCCUPIED, FREE),
          OCCUPIED, Set.of(FREE),
          OUT_OF_SERVICE, Set.of(FREE));

  public boolean canTransitionTo(SpotState next) {
    return LEGAL.getOrDefault(this, Set.of()).contains(next);
  }
}
