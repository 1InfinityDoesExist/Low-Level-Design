package com.codivora.education.cart.pricing;

import com.codivora.education.cart.domain.Cart;
import com.codivora.education.cart.domain.Money;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class PricingPipeline {
  private final List<PricingRule> rules;
  private final ShippingStrategy shipping;
  private final TaxStrategy tax;

  public PricingPipeline(List<PricingRule> rules, ShippingStrategy shipping, TaxStrategy tax) {
    this.rules = List.copyOf(rules);
    this.shipping = shipping;
    this.tax = tax;
  }

  public PriceBreakdown price(Cart cart) {
    Money subtotal = cart.subtotal();
    Money runningBase = subtotal;
    Money discountTotal = Money.zero();
    List<AppliedDiscount> applied = new ArrayList<>();
    for (PricingRule rule : resolve(cart)) {
      Money discount = rule.discount(cart, runningBase);
      if (discount.isPositive()) {
        Money capped = discount.isGreaterThan(runningBase) ? runningBase : discount;
        runningBase = runningBase.minus(capped).clampAtZero();
        discountTotal = discountTotal.plus(capped);
        applied.add(new AppliedDiscount(rule.code(), capped));
      }
    }
    Money shippingCost = shipping.cost(cart, runningBase);
    Money taxCost = tax.tax(runningBase, cart.region());
    Money total = runningBase.plus(shippingCost).plus(taxCost);
    return new PriceBreakdown(
        subtotal, discountTotal, runningBase, shippingCost, taxCost, total, applied);
  }

  private List<PricingRule> resolve(Cart cart) {
    List<PricingRule> eligible = new ArrayList<>();
    Map<String, PricingRule> bestByGroup = new LinkedHashMap<>();
    for (PricingRule rule : rules) {
      if (!rule.applies(cart)) {
        continue;
      }
      Optional<String> group = rule.exclusivityGroup();
      if (group.isEmpty()) {
        eligible.add(rule);
        continue;
      }
      PricingRule current = bestByGroup.get(group.get());
      if (current == null || betterDiscount(cart, rule, current)) {
        bestByGroup.put(group.get(), rule);
      }
    }
    eligible.addAll(bestByGroup.values());
    return rules.stream().filter(eligible::contains).toList();
  }

  private boolean betterDiscount(Cart cart, PricingRule candidate, PricingRule current) {
    return candidate
        .discount(cart, cart.subtotal())
        .isGreaterThan(current.discount(cart, cart.subtotal()));
  }
}
