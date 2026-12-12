package com.codivora.education.cart.pricing;

import java.util.Map;

public record RuleConfig(
    RuleType type, String code, Map<String, String> params, RuleConstraints constraints) {
  public RuleConfig {
    params = Map.copyOf(params);
    if (constraints == null) {
      constraints = RuleConstraints.none();
    }
  }
}
