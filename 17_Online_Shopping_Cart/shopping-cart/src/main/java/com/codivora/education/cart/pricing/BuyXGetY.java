package com.codivora.education.cart.pricing;

import com.codivora.education.cart.domain.Cart;
import com.codivora.education.cart.domain.Money;

public final class BuyXGetY extends AbstractPricingRule {
  private final String productId;
  private final int buy;
  private final int free;

  public BuyXGetY(String code, String productId, int buy, int free, RuleConstraints constraints) {
    super(code, true, constraints);
    if (buy <= 0 || free <= 0) {
      throw new IllegalArgumentException("buy and free must be positive");
    }
    this.productId = productId;
    this.buy = buy;
    this.free = free;
  }

  @Override
  protected boolean eligible(Cart cart) {
    return cart.item(productId).map(item -> item.quantity() >= buy + free).orElse(false);
  }

  @Override
  public Money discount(Cart cart, Money runningBase) {
    return cart.item(productId)
        .map(
            item -> {
              int groupSize = buy + free;
              int freeUnits = (item.quantity() / groupSize) * free;
              return item.unitPriceAtAdd().times(freeUnits);
            })
        .orElse(Money.zero());
  }
}
