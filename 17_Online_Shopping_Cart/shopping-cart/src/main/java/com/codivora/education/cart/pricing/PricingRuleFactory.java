package com.codivora.education.cart.pricing;

import com.codivora.education.cart.domain.Money;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Function;

public final class PricingRuleFactory {
  private static final Map<RuleType, Function<RuleConfig, PricingRule>> BUILDERS =
      new EnumMap<>(RuleType.class);

  static {
    BUILDERS.put(
        RuleType.PERCENT_OFF,
        config ->
            new PercentOff(config.code(), config.params().get("percent"), config.constraints()));
    BUILDERS.put(
        RuleType.FLAT_OFF,
        config ->
            new FlatOff(
                config.code(), Money.of(config.params().get("amount")), config.constraints()));
    BUILDERS.put(
        RuleType.BUY_X_GET_Y,
        config ->
            new BuyXGetY(
                config.code(),
                config.params().get("productId"),
                Integer.parseInt(config.params().get("buy")),
                Integer.parseInt(config.params().get("free")),
                config.constraints()));
    BUILDERS.put(
        RuleType.SPEND_AND_SAVE,
        config ->
            new SpendAndSave(
                config.code(), Money.of(config.params().get("reward")), config.constraints()));
  }

  private PricingRuleFactory() {}

  public static PricingRule from(RuleConfig config) {
    return BUILDERS.get(config.type()).apply(config);
  }
}
