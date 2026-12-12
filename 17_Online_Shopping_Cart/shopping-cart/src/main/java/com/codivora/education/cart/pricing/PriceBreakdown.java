package com.codivora.education.cart.pricing;

import com.codivora.education.cart.domain.Money;
import java.util.List;

public record PriceBreakdown(
    Money subtotal,
    Money discountTotal,
    Money discountedBase,
    Money shipping,
    Money tax,
    Money total,
    List<AppliedDiscount> appliedDiscounts) {
  public PriceBreakdown {
    appliedDiscounts = List.copyOf(appliedDiscounts);
  }
}
