package com.codivora.education.cart.pricing;

import com.codivora.education.cart.domain.Cart;
import java.util.Optional;

public abstract class AbstractPricingRule implements PricingRule {
  private final String code;
  private final boolean automatic;
  private final RuleConstraints constraints;

  protected AbstractPricingRule(String code, boolean automatic, RuleConstraints constraints) {
    this.code = code;
    this.automatic = automatic;
    this.constraints = constraints == null ? RuleConstraints.none() : constraints;
  }

  @Override
  public String code() {
    return code;
  }

  @Override
  public boolean applies(Cart cart) {
    if (!constraints.satisfied(cart)) {
      return false;
    }
    if (!automatic && !cart.hasCoupon(code)) {
      return false;
    }
    return eligible(cart);
  }

  protected boolean eligible(Cart cart) {
    return true;
  }

  @Override
  public boolean stackable() {
    return constraints.stackable();
  }

  @Override
  public Optional<String> exclusivityGroup() {
    return constraints.exclusivityGroup();
  }
}
