package com.codivora.education.cart.pricing;

import com.codivora.education.cart.domain.Cart;
import com.codivora.education.cart.domain.Money;

public final class FlatOff extends AbstractPricingRule {
  private final Money amount;

  public FlatOff(String code, Money amount, RuleConstraints constraints) {
    super(code, false, constraints);
    this.amount = amount;
  }

  @Override
  public Money discount(Cart cart, Money runningBase) {
    return amount;
  }
}
