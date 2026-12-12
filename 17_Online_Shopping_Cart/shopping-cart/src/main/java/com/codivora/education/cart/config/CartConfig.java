package com.codivora.education.cart.config;

import com.codivora.education.cart.catalog.ProductCatalog;
import com.codivora.education.cart.domain.Money;
import com.codivora.education.cart.domain.Product;
import com.codivora.education.cart.inventory.InventoryService;
import com.codivora.education.cart.pricing.FlatRateShipping;
import com.codivora.education.cart.pricing.PricingPipeline;
import com.codivora.education.cart.pricing.PricingRule;
import com.codivora.education.cart.pricing.PricingRuleFactory;
import com.codivora.education.cart.pricing.RegionTax;
import com.codivora.education.cart.pricing.RuleConfig;
import com.codivora.education.cart.pricing.RuleConstraints;
import com.codivora.education.cart.pricing.RuleType;
import java.util.List;
import java.util.Map;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CartConfig {
  @Bean
  public PricingPipeline pricingPipeline() {
    List<RuleConfig> configs =
        List.of(
            new RuleConfig(
                RuleType.BUY_X_GET_Y,
                "B2G1_SHIRT",
                Map.of("productId", "p-shirt", "buy", "2", "free", "1"),
                RuleConstraints.none()),
            new RuleConfig(
                RuleType.PERCENT_OFF,
                "SAVE10",
                Map.of("percent", "10"),
                RuleConstraints.minSpend(Money.of(500))),
            new RuleConfig(
                RuleType.SPEND_AND_SAVE,
                "SPEND2000",
                Map.of("reward", "200"),
                RuleConstraints.minSpend(Money.of(2000))));
    List<PricingRule> rules = configs.stream().map(PricingRuleFactory::from).toList();
    return new PricingPipeline(
        rules, new FlatRateShipping(Money.of(99), Money.of(2000)), RegionTax.standard());
  }

  @Bean
  public CommandLineRunner seedData(ProductCatalog catalog, InventoryService inventory) {
    return args -> {
      seed(catalog, inventory, "p-shirt", "Cotton Shirt", "APPAREL", Money.of(400), 50);
      seed(catalog, inventory, "p-jeans", "Denim Jeans", "APPAREL", Money.of(1200), 20);
      seed(catalog, inventory, "p-mug", "Coffee Mug", "HOME", Money.of(250), 5);
      seed(catalog, inventory, "p-phone", "Budget Phone", "ELECTRONICS", Money.of(9999), 3);
    };
  }

  private void seed(
      ProductCatalog catalog,
      InventoryService inventory,
      String id,
      String name,
      String category,
      Money price,
      int stock) {
    catalog.save(new Product(id, name, category, price));
    inventory.restock(id, stock);
  }
}
