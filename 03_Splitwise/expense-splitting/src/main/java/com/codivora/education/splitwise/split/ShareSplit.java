package com.codivora.education.splitwise.split;

import com.codivora.education.splitwise.money.Money;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.springframework.stereotype.Component;

@Component
public final class ShareSplit implements SplitStrategy {
  @Override
  public SplitType type() {
    return SplitType.SHARE;
  }

  @Override
  public Map<String, Money> computeShares(Money total, SplitInput input) {
    List<String> participants = input.participants();
    List<Long> weights = input.parts();
    if (weights.size() != participants.size()) {
      throw new IllegalArgumentException("one weight required per participant");
    }
    long[] weightArray = weights.stream().mapToLong(Long::longValue).toArray();
    long[] shares = WeightedAllocator.allocate(total.asPaise(), weightArray);
    return IntStream.range(0, participants.size())
        .boxed()
        .collect(
            Collectors.toMap(
                participants::get,
                i -> Money.ofPaise(shares[i]),
                (first, second) -> second,
                LinkedHashMap::new));
  }
}
