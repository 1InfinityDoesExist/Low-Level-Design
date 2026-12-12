package com.codivora.education.atm.cash;

import com.codivora.education.atm.domain.Denomination;
import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

public final class GreedyDispenseStrategy implements DispenseStrategy {
  @Override
  public Optional<Map<Denomination, Integer>> plan(int rupees, Map<Denomination, Integer> stock) {
    if (rupees < 0) {
      return Optional.empty();
    }
    Map<Denomination, Integer> plan = new EnumMap<>(Denomination.class);
    int remaining = rupees;
    for (Denomination denomination : Denomination.values()) {
      int available = stock.getOrDefault(denomination, 0);
      int wanted = remaining / denomination.rupees();
      int take = Math.min(wanted, available);
      if (take > 0) {
        plan.put(denomination, take);
        remaining -= take * denomination.rupees();
      }
    }
    return remaining == 0 ? Optional.of(plan) : Optional.empty();
  }

  @Override
  public String label() {
    return "greedy";
  }
}
