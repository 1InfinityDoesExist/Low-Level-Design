package com.codivora.education.splitwise.split;

import com.codivora.education.splitwise.money.Money;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public final class SplitFactory {
  private final Map<SplitType, SplitStrategy> strategies = new EnumMap<>(SplitType.class);

  public SplitFactory(List<SplitStrategy> discovered) {
    discovered.forEach(strategy -> strategies.put(strategy.type(), strategy));
  }

  public SplitStrategy create(SplitType type) {
    SplitStrategy strategy = strategies.get(type);
    if (strategy == null) {
      throw new IllegalArgumentException("no split strategy for type " + type);
    }
    return strategy;
  }

  public Map<String, Money> split(Money total, SplitInput input) {
    return create(input.type()).computeShares(total, input);
  }
}
