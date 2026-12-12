package com.codivora.education.cart.pricing;

import com.codivora.education.cart.domain.Cart;
import com.codivora.education.cart.domain.Money;
import java.util.Optional;

public interface PricingRule {
  String code();

  boolean applies(Cart cart);

  Money discount(Cart cart, Money runningBase);

  boolean stackable();

  Optional<String> exclusivityGroup();
}
