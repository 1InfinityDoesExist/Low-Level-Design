package com.codivora.education.atm.cash;

import com.codivora.education.atm.domain.Denomination;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

public final class BoundedDpDispenseStrategy implements DispenseStrategy {
  private static final int UNREACHABLE = Integer.MAX_VALUE / 2;

  @Override
  public Optional<Map<Denomination, Integer>> plan(int rupees, Map<Denomination, Integer> stock) {
    if (rupees < 0) {
      return Optional.empty();
    }
    Denomination[] denominations = Denomination.values();
    int count = denominations.length;
    int[][] minNotes = new int[count + 1][rupees + 1];
    Arrays.stream(minNotes).forEach(row -> Arrays.fill(row, UNREACHABLE));
    minNotes[0][0] = 0;
    for (int i = 1; i <= count; i++) {
      int value = denominations[i - 1].rupees();
      int cap = stock.getOrDefault(denominations[i - 1], 0);
      for (int amount = 0; amount <= rupees; amount++) {
        int best = UNREACHABLE;
        for (int used = 0; used <= cap && used * value <= amount; used++) {
          int prior = minNotes[i - 1][amount - used * value];
          if (prior != UNREACHABLE) {
            best = Math.min(best, prior + used);
          }
        }
        minNotes[i][amount] = best;
      }
    }
    if (minNotes[count][rupees] >= UNREACHABLE) {
      return Optional.empty();
    }
    return Optional.of(reconstruct(denominations, stock, minNotes, rupees));
  }

  private Map<Denomination, Integer> reconstruct(
      Denomination[] denominations,
      Map<Denomination, Integer> stock,
      int[][] minNotes,
      int rupees) {
    Map<Denomination, Integer> plan = new EnumMap<>(Denomination.class);
    int amount = rupees;
    for (int i = denominations.length; i >= 1; i--) {
      int value = denominations[i - 1].rupees();
      int cap = stock.getOrDefault(denominations[i - 1], 0);
      for (int used = 0; used <= cap && used * value <= amount; used++) {
        if (minNotes[i - 1][amount - used * value] + used == minNotes[i][amount]) {
          if (used > 0) {
            plan.put(denominations[i - 1], used);
          }
          amount -= used * value;
          break;
        }
      }
    }
    return plan;
  }

  @Override
  public String label() {
    return "bounded-dp";
  }
}
