package com.codivora.education.splitwise.split;

import com.codivora.education.splitwise.money.Money;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public final class EqualSplit implements SplitStrategy {
  @Override
  public SplitType type() {
    return SplitType.EQUAL;
  }

  @Override
  public Map<String, Money> computeShares(Money total, SplitInput input) {
    List<String> participants = input.participants();
    long[] weights = participants.stream().mapToLong(participant -> 1L).toArray();
    long[] shares = WeightedAllocator.allocate(total.asPaise(), weights);
    Map<String, Money> result = new LinkedHashMap<>();
    for (int i = 0; i < participants.size(); i++) {
      result.put(participants.get(i), Money.ofPaise(shares[i]));
    }
    return result;
  }
}
