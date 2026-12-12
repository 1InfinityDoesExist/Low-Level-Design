package com.codivora.education.vendingmachine.change;

import com.codivora.education.vendingmachine.domain.Denomination;
import com.codivora.education.vendingmachine.domain.Money;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface ChangeStrategy {
  Optional<List<Denomination>> makeChange(Money amount, Map<Denomination, Integer> available);
}
