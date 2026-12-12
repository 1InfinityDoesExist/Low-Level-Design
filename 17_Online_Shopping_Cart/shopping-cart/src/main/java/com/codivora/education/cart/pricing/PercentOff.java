package com.codivora.education.cart.pricing;

import com.codivora.education.cart.domain.Cart;
import com.codivora.education.cart.domain.Money;

public final class PercentOff extends AbstractPricingRule {
  private final String percent;

  public PercentOff(String code, String percent, RuleConstraints constraints) {
    super(code, false, constraints);
    this.percent = percent;
  }

  @Override
  public Money discount(Cart cart, Money runningBase) {
    return runningBase.percent(percent);
  }
}
