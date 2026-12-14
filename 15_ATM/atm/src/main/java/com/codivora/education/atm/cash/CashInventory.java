package com.codivora.education.atm.cash;

import com.codivora.education.atm.domain.Denomination;
import com.codivora.education.atm.domain.Money;
import com.codivora.education.atm.exception.InsufficientCashException;
import java.util.EnumMap;
import java.util.Map;

public final class CashInventory {
  private final Map<Denomination, Integer> notes = new EnumMap<>(Denomination.class);

  public void load(Denomination denomination, int count) {
    if (count < 0) {
      throw new IllegalArgumentException("count must not be negative");
    }
    notes.merge(denomination, count, Integer::sum);
  }

  public Map<Denomination, Integer> snapshot() {
    return new EnumMap<>(notes);
  }

  public Money total() {
    long rupees =
        notes.entrySet().stream()
            .mapToLong(entry -> (long) entry.getKey().rupees() * entry.getValue())
            .sum();
    return Money.rupees(rupees);
  }

  public synchronized void remove(Map<Denomination, Integer> plan) {
    plan.entrySet().stream()
        .filter(entry -> notes.getOrDefault(entry.getKey(), 0) < entry.getValue())
        .findFirst()
        .ifPresent(
            entry -> {
              throw new InsufficientCashException("cassette " + entry.getKey() + " ran short");
            });
    plan.forEach((denomination, count) -> notes.merge(denomination, -count, Integer::sum));
  }
}
