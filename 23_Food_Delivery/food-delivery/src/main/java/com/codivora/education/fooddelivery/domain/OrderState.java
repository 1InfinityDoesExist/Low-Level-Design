package com.codivora.education.fooddelivery.domain;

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

  private static final Map<OrderState, Set<OrderState>> LEGAL =
      Map.of(
          PLACED, Set.of(CONFIRMED, REJECTED, CANCELLED),
          CONFIRMED, Set.of(PREPARING, CANCELLED),
          PREPARING, Set.of(READY, CANCELLED),
          READY, Set.of(PICKED_UP),
          PICKED_UP, Set.of(OUT_FOR_DELIVERY),
          OUT_FOR_DELIVERY, Set.of(DELIVERED));

  public boolean canTransitionTo(OrderState next) {
    return LEGAL.getOrDefault(this, Set.of()).contains(next);
  }

  public boolean isTerminal() {
    return LEGAL.getOrDefault(this, Set.of()).isEmpty();
  }
}
