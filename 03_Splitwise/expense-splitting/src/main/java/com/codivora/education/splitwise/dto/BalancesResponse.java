package com.codivora.education.splitwise.dto;

import com.codivora.education.splitwise.money.Money;
import java.util.LinkedHashMap;
import java.util.Map;

public record BalancesResponse(Map<String, String> net) {
  public static BalancesResponse from(Map<String, Money> balances) {
    Map<String, String> view = new LinkedHashMap<>();
    balances.forEach((user, amount) -> view.put(user, amount.toString()));
    return new BalancesResponse(view);
  }
}
