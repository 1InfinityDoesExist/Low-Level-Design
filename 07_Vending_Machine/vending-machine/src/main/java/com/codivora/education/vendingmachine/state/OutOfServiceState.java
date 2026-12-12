package com.codivora.education.vendingmachine.state;

import com.codivora.education.vendingmachine.domain.Denomination;
import com.codivora.education.vendingmachine.domain.Money;
import com.codivora.education.vendingmachine.domain.VendingMachine;

public final class OutOfServiceState implements VendingState {
  private final VendingMachine machine;

  public OutOfServiceState(VendingMachine machine) {
    this.machine = machine;
  }

  @Override
  public void insertMoney(Denomination denom) {
    throw new IllegalStateException("machine is out of service");
  }

  @Override
  public void selectItem(String slotCode) {
    throw new IllegalStateException("machine is out of service");
  }

  @Override
  public void dispense() {
    throw new IllegalStateException("machine is out of service");
  }

  @Override
  public void cancel() {
    machine.setLastRefund(Money.ZERO);
  }

  @Override
  public String name() {
    return "OUT_OF_SERVICE";
  }
}
