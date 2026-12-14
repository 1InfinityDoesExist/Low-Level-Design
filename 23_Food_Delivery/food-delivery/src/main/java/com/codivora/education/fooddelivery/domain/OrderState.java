package com.codivora.education.fooddelivery.domain;

import java.util.EnumMap;
import java.util.Map;
import java.util.Set;

public enum OrderState {
  PLACED,
  CONFIRMED,
  PREPARING,
  READY,
  PICKED_UP,
  OUT_FOR_DELIVERY,
  DELIVERED,
  CANCELLED,
  REJECTED;

  private static final Map<OrderState, Set<OrderState>> LEGAL = new EnumMap<>(OrderState.class);

  static {
    LEGAL.put(PLACED, Set.of(CONFIRMED, REJECTED, CANCELLED));
    LEGAL.put(CONFIRMED, Set.of(PREPARING, CANCELLED));
    LEGAL.put(PREPARING, Set.of(READY, CANCELLED));
    LEGAL.put(READY, Set.of(PICKED_UP));
    LEGAL.put(PICKED_UP, Set.of(OUT_FOR_DELIVERY));
    LEGAL.put(OUT_FOR_DELIVERY, Set.of(DELIVERED));
  }

  public boolean canTransitionTo(OrderState next) {
    return LEGAL.getOrDefault(this, Set.of()).contains(next);
  }

  public boolean isTerminal() {
    return LEGAL.getOrDefault(this, Set.of()).isEmpty();
  }
}
