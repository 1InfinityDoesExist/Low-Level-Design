package com.codivora.education.vendingmachine.change;

import com.codivora.education.vendingmachine.domain.Denomination;
import com.codivora.education.vendingmachine.domain.Money;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class GreedyChangeStrategy implements ChangeStrategy {
  @Override
  public Optional<List<Denomination>> makeChange(
      Money amount, Map<Denomination, Integer> available) {
    Map<Denomination, Integer> supply = new EnumMap<>(Denomination.class);
    available.forEach((denom, count) -> supply.put(denom, count));
    List<Denomination> picked = new ArrayList<>();
    Money remaining = amount;
    for (Denomination denom : Denomination.descendingByValue()) {
      int count = supply.getOrDefault(denom, 0);
      while (count > 0 && !remaining.isLessThan(denom.value())) {
        remaining = remaining.minus(denom.value());
        picked.add(denom);
        count--;
      }
    }
    return remaining.isZero() ? Optional.of(picked) : Optional.empty();
  }
}
