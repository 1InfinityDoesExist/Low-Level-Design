package com.codivora.education.vendingmachine.state;

import com.codivora.education.vendingmachine.domain.Denomination;
import com.codivora.education.vendingmachine.domain.VendingMachine;

public final class DispensingState implements VendingState {
  private final VendingMachine machine;

  public DispensingState(VendingMachine machine) {
    this.machine = machine;
  }

  @Override
  public void insertMoney(Denomination denom) {
    throw new IllegalStateException("dispensing in progress");
  }

  @Override
  public void selectItem(String slotCode) {
    throw new IllegalStateException("dispensing in progress");
  }

  @Override
  public void dispense() {
    machine.performDispense();
  }

  @Override
  public void cancel() {
    throw new IllegalStateException("cannot cancel while dispensing");
  }

  @Override
  public String name() {
    return "DISPENSING";
  }
}
