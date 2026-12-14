package com.codivora.education.splitwise.split;

import com.codivora.education.splitwise.money.Money;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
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
    return IntStream.range(0, participants.size())
        .boxed()
        .collect(
            Collectors.toMap(
                participants::get,
                i -> Money.ofPaise(amounts.get(i)),
                (first, second) -> second,
                LinkedHashMap::new));
  }
}
