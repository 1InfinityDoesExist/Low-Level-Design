package com.codivora.education.cart.pricing;

import com.codivora.education.cart.domain.Money;
import com.codivora.education.cart.domain.Region;
import java.util.Map;

public final class RegionTax implements TaxStrategy {
  private final Map<Region, String> ratePercentByRegion;

  public RegionTax(Map<Region, String> ratePercentByRegion) {
    this.ratePercentByRegion = Map.copyOf(ratePercentByRegion);
  }

  public static RegionTax standard() {
    return new RegionTax(
        Map.of(
            Region.KARNATAKA, "5",
            Region.MAHARASHTRA, "12",
            Region.DELHI, "8"));
  }

  @Override
  public Money tax(Money taxableBase, Region region) {
    String rate = ratePercentByRegion.getOrDefault(region, "0");
    return taxableBase.percent(rate);
  }
}
