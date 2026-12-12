package com.codivora.education.cart.pricing;

import com.codivora.education.cart.domain.Cart;
import com.codivora.education.cart.domain.Money;

public interface ShippingStrategy {
  Money cost(Cart cart, Money discountedBase);
}
