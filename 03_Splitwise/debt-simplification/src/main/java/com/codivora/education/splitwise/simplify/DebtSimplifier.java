package com.codivora.education.splitwise.simplify;

import com.codivora.education.splitwise.money.Money;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

public final class DebtSimplifier {
  public Map<String, Money> netFrom(List<RawDebt> debts) {
    Map<String, Money> net = new LinkedHashMap<>();
    for (RawDebt debt : debts) {
      net.merge(debt.from(), debt.amount().negate(), Money::plus);
      net.merge(debt.to(), debt.amount(), Money::plus);
    }
    return net;
  }

  public List<Transaction> simplify(Map<String, Money> netBalances) {
    assertConserved(netBalances);
    Comparator<NetBalance> byMagnitudeThenName =
        Comparator.comparingLong((NetBalance b) -> b.net().abs().asPaise())
            .reversed()
            .thenComparing(NetBalance::party);
    PriorityQueue<NetBalance> debtors = new PriorityQueue<>(byMagnitudeThenName);
    PriorityQueue<NetBalance> creditors = new PriorityQueue<>(byMagnitudeThenName);
    List<NetBalance> balances =
        netBalances.entrySet().stream()
            .map(entry -> new NetBalance(entry.getKey(), entry.getValue()))
            .toList();
    balances.stream().filter(NetBalance::owes).forEach(debtors::add);
    balances.stream().filter(NetBalance::isOwed).forEach(creditors::add);

    List<Transaction> settlements = new ArrayList<>();
    while (!debtors.isEmpty() && !creditors.isEmpty()) {
      NetBalance debtor = debtors.poll();
      NetBalance creditor = creditors.poll();
      Money settled = debtor.net().abs().min(creditor.net());
      settlements.add(new Transaction(debtor.party(), creditor.party(), settled));
      Money debtorLeft = debtor.net().plus(settled);
      Money creditorLeft = creditor.net().minus(settled);
      if (debtorLeft.isNegative()) {
        debtors.add(new NetBalance(debtor.party(), debtorLeft));
      }
      if (creditorLeft.isPositive()) {
        creditors.add(new NetBalance(creditor.party(), creditorLeft));
      }
    }
    return settlements;
  }

  public List<Transaction> simplifyDebts(List<RawDebt> debts) {
    return simplify(netFrom(debts));
  }

  private void assertConserved(Map<String, Money> netBalances) {
    Money sum = netBalances.values().stream().reduce(Money.zero(), Money::plus);
    if (!sum.isZero()) {
      throw new IllegalArgumentException("net balances must sum to zero, got " + sum);
    }
  }
}
