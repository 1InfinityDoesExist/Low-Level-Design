package com.codivora.education.cart.pricing;

import com.codivora.education.cart.domain.Money;

public final class PricingRuleFactory {
  private PricingRuleFactory() {}

  public static PricingRule from(RuleConfig config) {
    return switch (config.type()) {
      case PERCENT_OFF ->
          new PercentOff(config.code(), config.params().get("percent"), config.constraints());
      case FLAT_OFF ->
          new FlatOff(config.code(), Money.of(config.params().get("amount")), config.constraints());
      case BUY_X_GET_Y ->
          new BuyXGetY(
              config.code(),
              config.params().get("productId"),
              Integer.parseInt(config.params().get("buy")),
              Integer.parseInt(config.params().get("free")),
              config.constraints());
      case SPEND_AND_SAVE ->
          new SpendAndSave(
              config.code(), Money.of(config.params().get("reward")), config.constraints());
    };
  }
}
