package com.codivora.education.cart.dto;

import com.codivora.education.cart.pricing.AppliedDiscount;
import com.codivora.education.cart.pricing.PriceBreakdown;
import java.util.List;
import java.util.Map;

public record BreakdownView(
    String subtotal,
    String discountTotal,
    String shipping,
    String tax,
    String total,
    List<Map<String, String>> appliedDiscounts) {
  public static BreakdownView from(PriceBreakdown breakdown) {
    List<Map<String, String>> discounts =
        breakdown.appliedDiscounts().stream().map(BreakdownView::describe).toList();
    return new BreakdownView(
        breakdown.subtotal().toString(),
        breakdown.discountTotal().toString(),
        breakdown.shipping().toString(),
        breakdown.tax().toString(),
        breakdown.total().toString(),
        discounts);
  }

  private static Map<String, String> describe(AppliedDiscount discount) {
    return Map.of("code", discount.code(), "amount", discount.amount().toString());
  }
}
