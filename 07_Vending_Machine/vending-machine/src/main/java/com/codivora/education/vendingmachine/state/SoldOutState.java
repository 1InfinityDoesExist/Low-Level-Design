package com.codivora.education.vendingmachine.state;

import com.codivora.education.vendingmachine.domain.Denomination;
import com.codivora.education.vendingmachine.domain.Money;
import com.codivora.education.vendingmachine.domain.VendingMachine;
import com.codivora.education.vendingmachine.exception.OutOfStockException;

public final class SoldOutState implements VendingState {
  private final VendingMachine machine;

  public SoldOutState(VendingMachine machine) {
    this.machine = machine;
  }

  @Override
  public void insertMoney(Denomination denom) {
    throw new IllegalStateException("machine sold out; restock required");
  }

  @Override
  public void selectItem(String slotCode) {
    throw new OutOfStockException("machine sold out; restock required");
  }

  @Override
  public void dispense() {
    throw new IllegalStateException("machine sold out");
  }

  @Override
  public void cancel() {
    machine.setLastRefund(Money.ZERO);
  }

  @Override
  public String name() {
    return "SOLD_OUT";
  }
}
