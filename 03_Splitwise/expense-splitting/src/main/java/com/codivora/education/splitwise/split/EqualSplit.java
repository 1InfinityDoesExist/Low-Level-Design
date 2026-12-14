package com.codivora.education.splitwise.split;

import com.codivora.education.splitwise.money.Money;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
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
