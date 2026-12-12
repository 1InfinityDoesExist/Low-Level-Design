package com.codivora.education.cart.pricing;

import com.codivora.education.cart.domain.Cart;
import com.codivora.education.cart.domain.Money;

public final class FlatRateShipping implements ShippingStrategy {
  private final Money flatRate;
  private final Money freeOverThreshold;

  public FlatRateShipping(Money flatRate, Money freeOverThreshold) {
    this.flatRate = flatRate;
    this.freeOverThreshold = freeOverThreshold;
  }

  @Override
  public Money cost(Cart cart, Money discountedBase) {
    if (cart.isEmpty()) {
      return Money.zero();
    }
    return discountedBase.isLessThan(freeOverThreshold) ? flatRate : Money.zero();
  }
}
