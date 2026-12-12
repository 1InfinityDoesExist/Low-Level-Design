package com.codivora.education.cart.pricing;

import com.codivora.education.cart.domain.Money;
import com.codivora.education.cart.domain.Region;

public interface TaxStrategy {
  Money tax(Money taxableBase, Region region);
}
