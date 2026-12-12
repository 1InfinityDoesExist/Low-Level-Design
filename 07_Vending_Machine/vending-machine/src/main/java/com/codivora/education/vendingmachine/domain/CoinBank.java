package com.codivora.education.vendingmachine.domain;

import com.codivora.education.vendingmachine.change.ChangeStrategy;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

public final class CoinBank {
  private final Map<Denomination, Integer> vault = new EnumMap<>(Denomination.class);
  private final ChangeStrategy changeStrategy;

  public CoinBank(ChangeStrategy changeStrategy) {
    this.changeStrategy = Objects.requireNonNull(changeStrategy, "changeStrategy");
  }

  public void deposit(Denomination denom) {
    vault.merge(denom, 1, Integer::sum);
  }

  public void load(Denomination denom, int count) {
    if (count < 0) {
      throw new IllegalArgumentException("count cannot be negative");
    }
    vault.merge(denom, count, Integer::sum);
  }

  public boolean canMakeChange(Money amount) {
    return amount.isZero() || changeStrategy.makeChange(amount, vault).isPresent();
  }

  public Optional<List<Denomination>> dispenseChange(Money amount) {
    if (amount.isZero()) {
      return Optional.of(List.of());
    }
    Optional<List<Denomination>> change = changeStrategy.makeChange(amount, vault);
    change.ifPresent(this::withdraw);
    return change;
  }

  public void withdraw(List<Denomination> coins) {
    for (Denomination coin : coins) {
      int held = vault.getOrDefault(coin, 0);
      if (held <= 0) {
        throw new IllegalStateException("coin bank underflow for " + coin);
      }
      vault.put(coin, held - 1);
    }
  }

  public Map<String, Integer> snapshot() {
    return Denomination.descendingByValue().stream()
        .collect(
            Collectors.toMap(
                Denomination::name,
                denom -> vault.getOrDefault(denom, 0),
                (a, b) -> a,
                LinkedHashMap::new));
  }
}
