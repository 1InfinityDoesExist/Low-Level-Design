package com.codivora.education.vendingmachine.domain;

import java.util.List;

public record PurchaseResult(Product product, Money change, List<Denomination> changeCoins) {
  public PurchaseResult {
    changeCoins = List.copyOf(changeCoins);
  }
}
