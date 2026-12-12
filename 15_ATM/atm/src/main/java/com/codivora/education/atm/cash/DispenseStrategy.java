package com.codivora.education.atm.cash;

import com.codivora.education.atm.domain.Denomination;
import java.util.Map;
import java.util.Optional;

public interface DispenseStrategy {
  Optional<Map<Denomination, Integer>> plan(int rupees, Map<Denomination, Integer> stock);

  String label();
}
