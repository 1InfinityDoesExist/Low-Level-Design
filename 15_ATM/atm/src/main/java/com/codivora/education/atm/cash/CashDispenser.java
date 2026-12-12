package com.codivora.education.atm.cash;

import com.codivora.education.atm.domain.Denomination;
import com.codivora.education.atm.domain.Money;
import com.codivora.education.atm.exception.DispenseJamException;
import com.codivora.education.atm.exception.InsufficientCashException;
import java.util.Map;
import java.util.Optional;

public final class CashDispenser {
  private final CashInventory inventory;
  private final DispenseStrategy strategy;
  private boolean jamArmed;

  public CashDispenser(CashInventory inventory, DispenseStrategy strategy) {
    this.inventory = inventory;
    this.strategy = strategy;
  }

  public Optional<Map<Denomination, Integer>> canDispense(Money amount) {
    if (!amount.isWholeRupees() || !amount.isPositive()) {
      return Optional.empty();
    }
    return strategy.plan(amount.wholeRupees(), inventory.snapshot());
  }

  public Map<Denomination, Integer> dispense(Money amount) {
    if (jamArmed) {
      jamArmed = false;
      throw new DispenseJamException("cash dispenser jammed while counting notes");
    }
    Map<Denomination, Integer> plan =
        canDispense(amount)
            .orElseThrow(
                () ->
                    new InsufficientCashException(
                        "machine cannot dispense exact " + amount + " from stock"));
    inventory.remove(plan);
    return plan;
  }

  public void armJam() {
    this.jamArmed = true;
  }

  public Money cashOnHand() {
    return inventory.total();
  }
}
