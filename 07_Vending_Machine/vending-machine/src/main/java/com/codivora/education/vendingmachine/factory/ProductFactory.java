package com.codivora.education.vendingmachine.factory;

import com.codivora.education.vendingmachine.domain.Money;
import com.codivora.education.vendingmachine.domain.Product;

public final class ProductFactory {
  private ProductFactory() {}

  public static Product create(ProductType type) {
    return new Product(type.displayName(), Money.ofRupees(type.rupees()));
  }
}
