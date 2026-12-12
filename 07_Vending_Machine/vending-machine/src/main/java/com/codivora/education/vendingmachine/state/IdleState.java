package com.codivora.education.vendingmachine.state;

import com.codivora.education.vendingmachine.domain.Denomination;
import com.codivora.education.vendingmachine.domain.Money;
import com.codivora.education.vendingmachine.domain.VendingMachine;

public final class IdleState implements VendingState {
  private final VendingMachine machine;

  public IdleState(VendingMachine machine) {
    this.machine = machine;
  }

  @Override
  public void insertMoney(Denomination denom) {
    machine.addBalance(denom);
    machine.setState(machine.hasMoneyState());
  }

  @Override
  public void selectItem(String slotCode) {
    throw new IllegalStateException("insert money first");
  }

  @Override
  public void dispense() {
    throw new IllegalStateException("nothing to dispense");
  }

  @Override
  public void cancel() {
    machine.setLastRefund(Money.ZERO);
  }

  @Override
  public String name() {
    return "IDLE";
  }
}
