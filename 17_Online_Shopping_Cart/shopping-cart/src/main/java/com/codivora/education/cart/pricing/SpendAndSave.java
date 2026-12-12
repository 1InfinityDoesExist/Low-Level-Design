package com.codivora.education.cart.pricing;

import com.codivora.education.cart.domain.Cart;
import com.codivora.education.cart.domain.Money;

public final class SpendAndSave extends AbstractPricingRule {
  private final Money reward;

  public SpendAndSave(String code, Money reward, RuleConstraints constraints) {
    super(code, true, constraints);
    this.reward = reward;
  }

  @Override
  public Money discount(Cart cart, Money runningBase) {
    return reward;
  }
}
