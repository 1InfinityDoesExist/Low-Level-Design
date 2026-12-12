package com.codivora.education.splitwise.balance;

import com.codivora.education.splitwise.money.Money;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

public final class BalanceSheet {
  private final Map<String, Money> net = new LinkedHashMap<>();
  private final Map<String, Map<String, Money>> owed = new LinkedHashMap<>();

  public void reset() {
    net.clear();
    owed.clear();
  }

  public void applyExpense(String payer, Map<String, Money> shares) {
    Money total = shares.values().stream().reduce(Money.zero(), Money::plus);
    net.merge(payer, total, Money::plus);
    for (Map.Entry<String, Money> entry : shares.entrySet()) {
      String participant = entry.getKey();
      Money share = entry.getValue();
      net.merge(participant, share.negate(), Money::plus);
      if (!participant.equals(payer) && share.isPositive()) {
        owed.computeIfAbsent(participant, key -> new LinkedHashMap<>())
            .merge(payer, share, Money::plus);
      }
    }
  }

  public Map<String, Money> netBalances() {
    return net.entrySet().stream()
        .filter(entry -> !entry.getValue().isZero())
        .collect(
            Collectors.toMap(
                Map.Entry::getKey, Map.Entry::getValue, (a, b) -> a, LinkedHashMap::new));
  }

  public Money owes(String debtor, String creditor) {
    Money forward = owed.getOrDefault(debtor, Map.of()).getOrDefault(creditor, Money.zero());
    Money backward = owed.getOrDefault(creditor, Map.of()).getOrDefault(debtor, Money.zero());
    return forward.minus(backward);
  }
}
