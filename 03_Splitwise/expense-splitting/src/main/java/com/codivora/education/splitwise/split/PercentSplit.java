package com.codivora.education.splitwise.split;

import com.codivora.education.splitwise.money.Money;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public final class PercentSplit implements SplitStrategy {
  private static final long HUNDRED_PERCENT = 100L;

  @Override
  public SplitType type() {
    return SplitType.PERCENT;
  }

  @Override
  public Map<String, Money> computeShares(Money total, SplitInput input) {
    List<String> participants = input.participants();
    List<Long> percents = input.parts();
    if (percents.size() != participants.size()) {
      throw new IllegalArgumentException("one percent required per participant");
    }
    long percentSum = percents.stream().mapToLong(Long::longValue).sum();
    if (percentSum != HUNDRED_PERCENT) {
      throw new IllegalArgumentException("percents must sum to 100, got " + percentSum);
    }
    long[] weights = percents.stream().mapToLong(Long::longValue).toArray();
    long[] shares = WeightedAllocator.allocate(total.asPaise(), weights);
    Map<String, Money> result = new LinkedHashMap<>();
    for (int i = 0; i < participants.size(); i++) {
      result.put(participants.get(i), Money.ofPaise(shares[i]));
    }
    return result;
  }
}
