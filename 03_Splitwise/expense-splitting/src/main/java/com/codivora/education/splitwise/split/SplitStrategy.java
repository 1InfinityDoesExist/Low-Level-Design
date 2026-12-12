package com.codivora.education.splitwise.split;

import com.codivora.education.splitwise.money.Money;
import java.util.Map;

public interface SplitStrategy {
  SplitType type();

  Map<String, Money> computeShares(Money total, SplitInput input);
}
