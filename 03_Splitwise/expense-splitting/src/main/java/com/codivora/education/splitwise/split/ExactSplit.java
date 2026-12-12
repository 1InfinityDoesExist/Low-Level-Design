package com.codivora.education.splitwise.split;

import com.codivora.education.splitwise.money.Money;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public final class ExactSplit implements SplitStrategy {
  @Override
  public SplitType type() {
    return SplitType.EXACT;
  }

  @Override
  public Map<String, Money> computeShares(Money total, SplitInput input) {
    List<String> participants = input.participants();
    List<Long> amounts = input.parts();
    if (amounts.size() != participants.size()) {
      throw new IllegalArgumentException("one exact amount required per participant");
    }
    long sum = amounts.stream().mapToLong(Long::longValue).sum();
    if (sum != total.asPaise()) {
      throw new IllegalArgumentException(
          "exact shares must sum to the total " + total + ", got " + Money.ofPaise(sum));
    }
    Map<String, Money> result = new LinkedHashMap<>();
    for (int i = 0; i < participants.size(); i++) {
      result.put(participants.get(i), Money.ofPaise(amounts.get(i)));
    }
    return result;
  }
}
