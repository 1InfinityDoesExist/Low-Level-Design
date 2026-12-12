package com.codivora.education.vendingmachine.change;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public final class CoinChange {
  private CoinChange() {}

  public static Optional<List<Integer>> greedy(int[] coins, int amount) {
    Integer[] sorted = Arrays.stream(coins).boxed().toArray(Integer[]::new);
    Arrays.sort(sorted, Collections.reverseOrder());
    List<Integer> picked = new ArrayList<>();
    int remaining = amount;
    for (int coin : sorted) {
      while (coin <= remaining) {
        remaining -= coin;
        picked.add(coin);
      }
    }
    return remaining == 0 ? Optional.of(picked) : Optional.empty();
  }

  public static Optional<List<Integer>> minimum(int[] coins, int amount) {
    int[] best = new int[amount + 1];
    int[] pick = new int[amount + 1];
    Arrays.fill(best, Integer.MAX_VALUE);
    Arrays.fill(pick, -1);
    best[0] = 0;
    for (int value = 1; value <= amount; value++) {
      for (int coin : coins) {
        if (coin <= value
            && best[value - coin] != Integer.MAX_VALUE
            && best[value - coin] + 1 < best[value]) {
          best[value] = best[value - coin] + 1;
          pick[value] = coin;
        }
      }
    }
    if (best[amount] == Integer.MAX_VALUE) {
      return Optional.empty();
    }
    List<Integer> picked = new ArrayList<>();
    for (int value = amount; value > 0; value -= pick[value]) {
      picked.add(pick[value]);
    }
    return Optional.of(picked);
  }
}
