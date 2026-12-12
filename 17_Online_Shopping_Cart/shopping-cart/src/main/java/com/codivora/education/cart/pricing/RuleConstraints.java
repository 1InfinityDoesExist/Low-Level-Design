package com.codivora.education.cart.pricing;

import com.codivora.education.cart.domain.Cart;
import com.codivora.education.cart.domain.Money;
import java.time.Instant;
import java.util.Optional;

public record RuleConstraints(
    Money minSubtotal, Instant validUntil, boolean stackable, String group) {
  public RuleConstraints {
    if (minSubtotal == null) {
      minSubtotal = Money.zero();
    }
  }

  public static RuleConstraints none() {
    return new RuleConstraints(Money.zero(), null, true, null);
  }

  public static RuleConstraints minSpend(Money min) {
    return new RuleConstraints(min, null, true, null);
  }

  public boolean satisfied(Cart cart) {
    if (validUntil != null && Instant.now().isAfter(validUntil)) {
      return false;
    }
    return !cart.subtotal().isLessThan(minSubtotal);
  }

  public Optional<String> exclusivityGroup() {
    return Optional.ofNullable(group);
  }
}
